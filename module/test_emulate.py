#!/usr/bin/env python3
"""Emulate the qpnp_adaptive_charge driver and run the module helper against it.

The rules encoded here are the ones measured on the real device (XT2611-1, Android 17):
  * upper_limit must be greater than lower_limit; otherwise the written parameter falls back
    to its neutral value (upper -> 100, lower -> -1)
  * neutral / disabled state is upper=100 (or -1) and lower=-1
  * writes are only verified by reading back
The emulator watches the parameter files and applies those corrections, so the helper meets
exactly the behaviour it meets on the phone.
"""
import os, re, shutil, subprocess, sys, tempfile, threading, time

ROOT = os.path.dirname(os.path.abspath(__file__))
HELPER = os.path.join(ROOT, 'bin', 'chargelimit')


def read(p):
    try:
        return open(p).read().strip()
    except Exception:
        return ''


class Driver:
    def __init__(self, d):
        self.d = d
        os.makedirs(os.path.join(d, 'params'), exist_ok=True)
        self.upper = os.path.join(d, 'params', 'upper_limit')
        self.lower = os.path.join(d, 'params', 'lower_limit')
        self.blocking = os.path.join(d, 'params', 'blocking')
        self.set('upper', 100)
        self.set('lower', -1)
        self.set('blocking', 0)
        self._stop = False
        self._t = threading.Thread(target=self._loop, daemon=True)
        self._t.start()

    def set(self, which, v):
        open(getattr(self, which), 'w').write(str(v))

    def state(self):
        return read(self.upper), read(self.lower)

    def _loop(self):
        last = self.state()
        while not self._stop:
            cur = self.state()
            if cur != last:
                up, lo = cur
                try:
                    u = int(up); l = int(lo)
                except ValueError:
                    last = cur
                    time.sleep(0.02)
                    continue
                # the device rejects an out-of-order pair and neutrals the offending field
                if l >= 0 and u >= 0 and l >= u:
                    if int(last[1] or -1) != l:      # lower was just written -> neutral it
                        self.set('lower', -1)
                    else:                            # upper was just written -> neutral it
                        self.set('upper', 100)
                    cur = self.state()
                last = cur
            time.sleep(0.02)

    def stop(self):
        self._stop = True


def run(driver, conf, *args, expect_ok=True):
    env = dict(os.environ, CL_PARAMS=os.path.join(driver.d, 'params'), CL_CONF=conf)
    p = subprocess.run(['sh', HELPER, *args], capture_output=True, text=True, env=env, timeout=60)
    out = (p.stdout + p.stderr).strip()
    ok = p.returncode == 0
    if expect_ok and not ok:
        raise AssertionError(f"command failed: {args}\n{out}")
    return ok, out


def check(name, cond, detail=''):
    print(('PASS  ' if cond else 'FAIL  ') + name + ('' if cond else f'   [{detail}]'))
    return cond


def main():
    tmp = tempfile.mkdtemp(prefix='clmod-')
    conf = os.path.join(tmp, 'config.conf')
    results = []
    try:
        d = Driver(os.path.join(tmp, 'sys'))

        # 1. fresh device: neutral state
        ok, out = run(d, conf, 'status')
        results.append(check('status on neutral device', 'upper=100' in out and 'lower=-1' in out, out))

        # 2. presets
        for n in (80, 85, 90, 95):
            ok, out = run(d, conf, 'set', str(n))
            u, l = d.state()
            results.append(check(f'set {n}% -> {u}/{l}', u == str(n) and l == str(n - 5), out))

        # 3. lower-to-upper preset change (ordering must be fixed by the helper)
        ok, out = run(d, conf, 'set', '80')
        u, l = d.state()
        results.append(check('set 80 after 95 (ordering handled)', u == '80' and l == '75', out))

        # 4. off
        ok, out = run(d, conf, 'off')
        u, l = d.state()
        results.append(check(f'off -> neutral ({u}/{l})', u in ('100', '-1') and l == '-1', out))

        # 5. saved config reflects state
        ok, out = run(d, conf, 'status')
        results.append(check('config persisted', 'saved=off' in out, out))

        # 6. boot applies the saved value
        run(d, conf, 'set', '90')
        run(d, conf, 'off')                       # neutral device, saved=off
        run(d, conf, 'set', '95')
        d.set('upper', 100); d.set('lower', -1)   # simulate reboot: driver back to neutral
        time.sleep(0.1)
        ok, out = run(d, conf, 'boot')
        u, l = d.state()
        results.append(check(f'boot re-applies 95 ({u}/{l})', u == '95' and l == '90', out))

        # 7. autoboot toggle honoured
        run(d, conf, 'autoboot', '0')
        d.set('upper', 100); d.set('lower', -1); time.sleep(0.1)
        ok, out = run(d, conf, 'boot')
        u, _ = d.state()
        results.append(check('autoboot off -> boot does nothing', u == '100', out))
        run(d, conf, 'autoboot', '1')

        # 8. next cycle
        run(d, conf, 'set', '80')
        seen = []
        for _ in range(4):
            run(d, conf, 'next')
            seen.append(read(d.upper))
        results.append(check(f'next cycles 85,90,95,off (got {seen})', seen == ['85', '90', '95', 'off' if False else '100'], str(seen)))

        # 9. invalid input rejected, state untouched
        run(d, conf, 'set', '95')
        for bad in ('49', '101', 'abc', ''):
            ok, out = run(d, conf, 'set', bad, expect_ok=False)
            u, l = d.state()
            results.append(check(f'rejects {bad!r} and leaves 95/90',
                                  (not ok) and u == '95' and l == '90', out))

        # 10. unsupported device: no writable node
        envconf = os.path.join(tmp, 'c2.conf')
        p = subprocess.run(['sh', HELPER, 'set', '90'], capture_output=True, text=True, timeout=30,
                           env=dict(os.environ, CL_PARAMS=os.path.join(tmp, 'nope'), CL_CONF=envconf))
        results.append(check('unsupported device exits 2 on set', p.returncode == 2, p.stdout + p.stderr))
        p = subprocess.run(['sh', HELPER, 'status'], capture_output=True, text=True, timeout=30,
                           env=dict(os.environ, CL_PARAMS=os.path.join(tmp, 'nope'), CL_CONF=envconf))
        results.append(check('status still works without nodes', p.returncode == 0, p.stdout))

        # 11. bypass untouched: helper must never mention charging-enable paths
        src = '\n'.join(l.split('#', 1)[0] for l in open(HELPER))  # strip comments: match code only
        results.append(check('never touches charging-enable / bypass paths',
                             not re.search(r'input_suspend|battery_charging_enabled|moto_extend', src), ''))

        d.stop()
    finally:
        shutil.rmtree(tmp, ignore_errors=True)

    print(f"\n{sum(results)}/{len(results)} checks passed")
    return 0 if all(results) else 1


if __name__ == '__main__':
    sys.exit(main())

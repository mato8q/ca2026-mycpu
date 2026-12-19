// this note was written by Keira J.
----
# T1 Q3: Counting Loops

## 1. Experiment parameters

- Student ID: P76157014
- Benchmark: Dhrystone
- First experiment: 1900 loops
- Second experiment: 1000 loops

## 2. Experimental results

I built and ran two versions of Dhrystone with different
loop counts. Both programs completed successfully.

| Metric | 1900 loops | 1000 loops |
|---|---:|---:|
| Measured cycles | 929183 | 489083 |
| Measured instret | 929182 | 489082 |
| Cycles per loop | 489 | 489 |
| Full-run cycles | 961971 | 521551 |
| Full-run instret | 961971 | 521551 |
| DMIPS/MHz*1000 | 1163 | 1163 |
| Result | PASS | PASS |

## 3. Calculating cycles per loop

I used the measured cycle count rather than the full-run
cycle count because the experiment focuses on the
measured benchmark region.

The total measured cycles can be expressed as:

C = N * L + O

where:

- C is the measured cycle count.
- N is the number of loops.
- L is the number of cycles per loop.
- O is the overhead outside the loop within the
  measured region.

From the two experiments:

    929183 = 1900L + O
    489083 = 1000L + O

Subtracting the second equation from the first:

    440100 = 900L
    L = 440100 / 900
    L = 489 cycles/loop

Then, I calculated the overhead:

    O = 489083 - (1000 * 489)
    O = 83 cycles

Therefore, the final equation is:

    C(N) = 489N + 83

The calculated value of 489 cycles per loop matches
the value reported by the benchmark.

## 4. Retire log analysis

Although the full-run cycles and instret are equal,
the measured performance counters differ by one:

```text
perf: cycles 489083
perf: instret 489082
```

To investigate this difference, I generated a retire
log using the 1000-loop program.

```bash
make sim ELF=../build/loops1000/sw/mycpu/rv32i/dhrystone.elf \
SIM_ARGS=+retire-log=q3-1000.log
```

I then extracted the SimCtrl register reads:

```bash
grep -n 'mem=r:10001' q3-1000.log
```

The following records show where the low-word CYCLE
and INSTRET counters were read:

| Counter | Address | Start record | End record |
|---|---|---:|---:|
| CYCLE_LO | 0x10001008 | 11053 | 500136 |
| INSTRET_LO | 0x10001010 | 11093 | 500175 |

The difference between the start and end record
numbers is:

    CYCLE   = 500136 - 11053 = 489083
    INSTRET = 500175 - 11093 = 489082

These results match the measured performance counters.

At the beginning of the measurement, the distance
between reading CYCLE and INSTRET is:

    11093 - 11053 = 40 instructions

At the end of the measurement, the distance is:

    500175 - 500136 = 39 instructions

Therefore, the difference between the two measured
intervals is:

    40 - 39 = 1

This explains why the measured cycle count is one
greater than the measured instret count.

The difference is caused by the different counter
sampling intervals, not by a hardware stall.

## 5. Conclusion

Both Dhrystone experiments completed successfully.

From the two measurements, I calculated that each
loop requires 489 cycles, with an additional overhead
of 83 cycles within the measured region.

The retire log also confirmed that the difference
between the measured cycles and instret comes from
the timing of the counter reads.

This experiment helped me understand how benchmark
performance is measured and why the measurement
boundaries must be considered when comparing counters.
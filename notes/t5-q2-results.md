# T5.Q2 — RAM wait state experiment
Supharada Jundok
std id: P76157014

## Configuration and prediction

- Benchmark: dhrystone, rv32im_zicsr, Forward, SYNC_READ=1.
- RAM_WAIT=3, compared with RAM_WAIT=0.
- Prediction committed and pushed before the experiment: 963872fdb3.
- Prediction gate confirmed that commit during build and simulation.

## Prediction versus measurement

Use the HPM measurement window consistently for cycle and CPI comparisons.

| Quantity | Baseline (wait=0) | Prediction (wait=3) | Measured (wait=3) |
|---|---:|---:|---:|
| HPM cycles | 481599 | 1500231 | 1169700 |
| HPM instret | 243041 | 243041 | 243041 |
| CPI (HPM cycles / instret) | 1.982 | 6.173 | 4.813 |
| HPM6 | 43509 | 772632 | 442129 |
| HPM7 | 96503 | 386012 | 386012 |
| HPM8 | 28 | 28 | 0 |

The measured cycle count is 330531 below the prediction (22.03% below the predicted value). The measured run is 2.429 times as long as the zero-wait baseline. The number of retired instructions is unchanged in the HPM window.

The prediction assumed three additional instruction wait cycles per retired instruction, resulting in HPM6 = 43509 + 3 * 243041 = 772632. The measured HPM6 is 442129, so the assumed instruction-side penalty was too large. Instruction fetching can overlap with other pipeline work; not every additional RAM wait cycle is charged as an instruction-wait bubble. The measured HPM7 exactly matches 4 * 96503 = 386012. HPM8 also differs by 28. The cycle error is accounted for by (442129 - 772632) + (0 - 28) = -330531.

The measured cycle partition is:

    243041 + 0 + 0 + 11500 + 87018 + 442129 + 386012 + 0
      = 1169700

HPM2 = 43509 counts taken branches and is not an additional disjoint cycle bucket.

The benchmark's own measurement reports 1169596 cycles, 243020 instructions, CPI 4.813 and DMIPS/MHz*1000 = 243. The complete simulation reports 1323218 cycles, 273398 instructions and check: PASS. These are different measurement windows.

## Waveform evidence

The Surfer trace q2-wait3.fst was produced with +trace-start=1200000. The cropped screenshot shows clock, instruction and data ARVALID, ARREADY, ARADDR and RVALID. The data read of 0x803fff70 has an approximately eight-ps interval between corresponding AR and R pulses, or four simulated clock periods at two ps per cycle. This agrees with one base response cycle and three added wait cycles. RREADY is held high in Axi4LiteMaster; the trace screenshot does not display it, so its value is derived from the RTL, not a separate measured signal. Simultaneous instruction AR and R pulses can belong to different transactions.

Raw bench CSV, simulation logs and FST are retained locally under ../T5-evidence/logs/. The screenshot is saved separately for the report.

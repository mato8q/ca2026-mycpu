# T4 Q1: Measurement Results
Supharada Jundok
std id: p76157014
## Configuration

- Variant: Forward
- I_WAIT: 4
- D_WAIT: 4
- Benchmark: Dhrystone
- Prediction commit: 22a8841

## Prediction and Measurement

| Metric | Predicted | Actual |
|---|---:|---:|
| HPM6 | 174036 | 181539 |
| HPM7 | 386012 | 386012 |
| HPM cycles | 901635 | 909138 |
| CPI | 3.710 | 3.741 |

The predicted number of data-side wait cycles matches the actual measurement exactly. The 96503 RAM accesses each contribute four wait cycles, producing 386012 cycles.

The instruction-side wait prediction underestimates the actual measurement by 7503 cycles. The prediction assumes four additional cycles per redirect and does not fully account for fetch queue capacity and outstanding requests. These are possible contributors to the difference.

The HPM cycle prediction differs from the measured value by approximately 0.83 percent.

## Performance Counter Verification

The retired instruction count remains unchanged at 243041 within the HPM measurement region.

Events 1, 2, 3, 4, 5, and 8 remain unchanged. Only instruction-side and data-side wait events increase.

The counter partition is verified:

909138 - 243041 = 666097

11500 + 87018 + 181539 + 386012 + 28 = 666097

Therefore, the measured counter partition is consistent.

All ten benchmark entries completed with exit code zero. The results demonstrate that increasing memory latency increases CPI without changing the measured Dhrystone instruction count.
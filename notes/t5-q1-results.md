# T5 Q1: Measurement Results
Student: Supharada Jundok
Student ID: P76157014

## Prediction Evidence

Prediction commit: 2944dd7

Benchmark: qrcode-table-M
Architecture: rv32im_zicsr
RAM_WAIT: 0
SYNC_READ: 1

## Prediction vs Measurement

| Counter | EarlyBranch Predicted | EarlyBranch Measured | Forward Predicted | Forward Measured |
|---|---:|---:|---:|---:|
| hpm_cycles | 1137936 | 1130140 | 1158528 | 1158528 |
| hpm_instret | 637732 | 637732 | 637732 | 637732 |
| HPM1 | 92548 | 92548 | 92548 | 92548 |
| HPM2 | 83770 | 83770 | 83770 | 83770 |
| HPM3 | 0 | 0 | 0 | 0 |
| HPM4 | 106402 | 106402 | 43225 | 43225 |
| HPM5 | 83770 | 75975 | 167540 | 167540 |
| HPM6 | 83770 | 83770 | 83770 | 83770 |
| HPM7 | 133679 | 133679 | 133679 | 133679 |
| HPM8 | 35 | 34 | 34 | 34 |

## Analysis

The Forward prediction matches all measured
performance counters exactly.

For EarlyBranch, the measured total is 7796
cycles lower than predicted, corresponding
to approximately 0.69 percent prediction error.

Both variants match the predicted instruction-side
and data-side wait counts exactly.

The EarlyBranch difference consists of 7795 fewer
flush bubbles and one fewer cycle in HPM8.

A likely explanation is that some redirect-related
bubbles overlap with memory stalls. The prediction
assumed independent costs and did not account for
this overlap. The exact overlap was not separately
measured.

## Counter Partition

EarlyBranch:

1130140 - 637732 = 492408

92548 + 106402 + 75975 + 83770 + 133679 + 34
= 492408

Forward:

1158528 - 637732 = 520796

92548 + 43225 + 167540 + 83770 + 133679 + 34
= 520796

The counter partition is exact for both variants.
Both benchmark runs have exit code 0.

## Evidence

- q1-EarlyBranch.log
- q1-Forward.log
- t5-q1-EarlyBranch.csv
- t5-q1-Forward.csv
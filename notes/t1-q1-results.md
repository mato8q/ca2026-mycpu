## 1. First measurement: Divider 7
- Cycles: 40013
- Instret: 40013
- Hardware stall: 0
- Extra instructions compared with baseline: 6389
- Prediction matched the measurement.


## 2. Retire log analysis
- STATUS reads: 747
- TXDATA writes: 232
- Failed STATUS checks: 515
- Instructions per polling loop: 7
- Total repeated polling instructions: 515 × 7 = 3605

## 3. Second prediction — Divider 1
note: 515*7 = 3605
- Predicted cycles: 40013 − 3605 = 36408
- Predicted instret: 36408
- Predicted hardware stalls: 0
- Assumption: The faster UART prevents the FIFO from becoming full.

## 4. Experimental Results and Discussion

In the first experiment with UART_DIVIDER = 7, I measured
40013 cycles and 40013 retired instructions. Compared with
the SimCtrl baseline of 33624 instructions, the UART console
required 6389 additional instructions.

From the retire log, I found 747 STATUS reads and 232 TXDATA
writes. Among these reads, 515 returned a value of zero,
indicating that the TX FIFO was full. Each repeated polling
iteration required seven instructions, resulting in an
additional 3605 instructions.

For the second experiment, I selected UART_DIVIDER = 1.
Since the UART transmits data faster, I predicted that
repeated polling would no longer be necessary. Therefore,
my predicted cycle and instruction counts were:

40013 - (515 * 7) = 36408

The actual simulation produced 36408 cycles and 36408
retired instructions, matching my prediction exactly.

| Metric | SimCtrl | Divider 7 | Divider 1 |
|---|---:|---:|---:|
| Cycles | 33624 | 40013 | 36408 |
| Instret | 33624 | 40013 | 36408 |
| Hardware stalls | 0 | 0 | 0 |
| CPI | 1.0 | 1.0 | 1.0 |

The results show that software polling increases the number
of executed instructions without causing hardware stalls.
A faster UART reduces this polling overhead.

If the program writes directly to TXDATA without checking
STATUS, the UART will delay its response whenever the TX FIFO
is full. In this case, the CPU must wait, so the cycle count
increases while instret remains unchanged during the stall.

Exercise 1.1 keeps the PC unchanged while the instruction
is waiting. Exercise 1.6 controls memory access completion,
and Exercise 1.7 forwards the correct device response to
the CPU. Together, these mechanisms allow the CPU to wait
until the UART accepts the data without losing characters.

Overall, both experiments matched my predictions. I also
learned the difference between software polling and hardware
stalls by comparing cycles, instret, and the retire log.
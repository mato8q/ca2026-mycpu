// this not was written by Keira J.
----
# T1 Q2: Experimental Results and Discussion

## 1. First experiment

I built the CPU with RAM_BYTES = 65536 and ran the
original quicksort program.

The simulation produced the following result:

```text
sim: halted: cause=5 (bad-address) pc=0x80000194 cycles=820 instret=819
make: *** [sim] Error 69
```

The simulator returned exit code 69, while the make
command returned exit code 2.

The measured halt cause and faulting PC matched
my prediction.

## 2. Retire log analysis

The last two instruction records were:

```text
pc=80000190 inst=fe010113 next=80000194 rd=2 val=803fffe0 mem=- csr=- trap=- halt=0 mip=-
pc=80000194 inst=00912a23 next=80000194 rd=0 val=00000000 mem=- csr=- trap=- halt=5 mip=-
```

The first instruction, addi sp, sp, -32, allocates
32 bytes of stack space and changes the stack pointer
to 0x803FFFE0.

The next instruction, sw s1, 20(sp), attempts to
write data to the following address:

Address = 0x803FFFE0 + 0x14
        = 0x803FFFF4

Since the last valid RAM address is 0x8000FFFF,
this memory access is outside the available RAM.

The DataBus detects the unmapped address and returns
an error response. The CPU then halts with BadAddress.
The PC remains unchanged, and no successful memory
write is recorded.

This behavior agrees with the prediction and shows
that the CPU correctly handles an invalid address.

## 3. Software modification

To solve this problem without modifying the RTL,
I temporarily changed software/runtime/link.ld.

```diff
- RAM (rwx) : ORIGIN = 0x80000000, LENGTH = 4M
+ RAM (rwx) : ORIGIN = 0x80000000, LENGTH = 64K

- __heap_end = __stack_top - 64K;
+ __heap_end = __stack_top - 16K;
```

The original linker script assumes a RAM size of
4 MiB. I changed it to 64 KiB to match the simulated RAM.

I also reduced the reserved stack size from 64 KiB
to 16 KiB so that the remaining 48 KiB could be used
for the program, data, and heap.

The new stack top is:

SP = 0x80000000 + 0x10000
   = 0x80010000

I rebuilt quicksort in a separate build directory:

```bash
make -C ../software quicksort BUILD=../build/q2-small
```

After rebuilding the program, I restored the original
linker script to avoid affecting other experiments.

## 4. Second experiment

I ran the modified ELF file using the same CPU
configuration with RAM_BYTES = 65536.

```text
n=200 min=-8376441 max=8366059
sorted=1 checksum=0xbbb77bac
cycles=31237 instret=31237
```

The program completed successfully without BadAddress.
This confirms that the modified memory layout solves
the problem and that the reserved 16 KiB stack is
sufficient for this experiment.

## 5. Comparison

| Metric | Before modification | After modification |
|---|---|---|
| Simulated RAM | 64 KiB | 64 KiB |
| Linker RAM size | 4 MiB | 64 KiB |
| Reserved stack | 64 KiB | 16 KiB |
| Stack top | 0x80400000 | 0x80010000 |
| BadAddress | Yes | No |
| Cycles | 820 | 31237 |
| Instret | 819 | 31237 |
| Program result | Halt | Success |

## 6. Conclusion

The experimental results matched my prediction.
The original program failed because the memory layout
defined by the linker did not match the actual RAM size.

By changing the RAM length and reducing the reserved
stack size, quicksort completed successfully without
any modification to the CPU's RTL.

This experiment helped me understand the relationship
between the linker script, stack pointer, memory map,
and the CPU's address error handling.
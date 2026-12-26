// SPDX-License-Identifier: MIT
// T5 Q3: RAM and VGA palette store latency

    .text
    .globl main
    .type main, @function

main:
    addi    sp, sp, -16
    sw      ra, 12(sp)

    la      t1, cell
    li      t2, 0x00123456
    li      t0, 8

ram_loop:
    sw      t2, 0(t1)
    addi    t0, t0, -1
    bnez    t0, ram_loop

    lw      t3, 0(t1)
    bne     t3, t2, fail

    li      t1, 0x20000040
    li      t0, 8

vga_loop:
    sw      t2, 0(t1)
    addi    t0, t0, -1
    bnez    t0, vga_loop

    lw      t3, 0(t1)
    bne     t3, t2, fail

    la      a0, message
    call    puts
    li      a0, 0
    j       finish

fail:
    li      a0, 1

finish:
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

    .size main, . - main

    .data
    .balign 4
cell:
    .word 0

    .section .rodata
message:
    .string "device-q3: PASS"
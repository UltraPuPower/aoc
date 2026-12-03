# make
# ./day2 day2_input.txt
# gdb --args ./day2 day2_input.txt

.data

file_mode:
    .asciz "r"

file_args_error_msg: 
    .asciz "Missing operands: FILES.\nMake sure you follow the following format:\n./day2 <fileName>.txt\n"

read_file_error_msg: 
    .asciz "Failed at reading file, closing\n"

waypoint_order:
    .asciz "roygbv"

length:
    .asciz "l: %d\n"

intermediate_msg:
    .asciz "Current: %d\n"

result_msg:
    .asciz "Resulting path size: %d\n"

max_path_msg:
    .asciz "Longest path for this sequence: %d*\n*assuming all letter appear at least once\n"

.text

.global main

main:
    # prologue
	pushq   %rbp
	movq    %rsp, %rbp
    subq    $16, %rsp

    # RDI = argc
    # RSI = argv

	cmpq    $2, %rdi                        # Check whether there is a file given
	jl      not_enough_args

	movq    8(%rsi), %rdi
	leaq    -8(%rbp), %rsi	                # Amount of bytes in -8(RBP)
	call    read_file

	test    %rax, %rax
	jz      read_file_failed
	movq    %rax, -16(%rbp)	                # Pointer to data in -16(RBP)

    movq    $length, %rdi
    movq    -8(%rbp), %rsi
    call    printf

    movq    -16(%rbp), %rdi
    movq    -8(%rbp), %rsi
    call    solveDay2

    # epilogue
endprogram:
    movq    %rbp, %rsp
    popq    %rbp

    movq    $0, %rdi
    call    exit
    
not_enough_args:
	movq $file_args_error_msg, %rdi
    call printf
	jmp endprogram

read_file_failed:
	movq $read_file_error_msg, %rdi
    call printf
	jmp endprogram

epilogue:
    movq %rbp, %rsp
    popq %rbp
    ret

# solveDay2
# Solves the AoC 2026 day 2 puzzle
# Arguments:
#   RDI: Pointer to input string
#   RSI: Length of input string
solveDay2:
    # prologue
	pushq   %rbp
	movq    %rsp, %rbp

    pushq   %rdi
    pushq   %rsi

    movq    $0, %rcx
    movq    -8(%rbp), %rsi
    movzb   (%rsi), %rsi

    moveThroughPoints:
        cmpq    $0, %rsi                        # is my character null (end of data)?
        je      finishedLoop

        movq    %rcx, %rax
        movq    $0, %rdx
        movq    $6, %r8
        divq    %r8

        movq    $waypoint_order, %rdi
        addq    %rdx, %rdi
        movzb   (%rdi), %rdi                    # character now in rdi

        incq    %rcx                            # Increment counter by 1

        cmpq    %rdi, %rsi                      # is my character matching?
        je      nextChar

        jmp     moveThroughPoints

        nextChar:
        incq    -8(%rbp)
        movq    -8(%rbp), %rsi
        movzb   (%rsi), %rsi                    # rsi contains current selected character in our large sequence

        jmp     moveThroughPoints

    finishedLoop:
    decq    %rcx

    movq    $result_msg, %rdi
    movq    %rcx, %rsi
    call    printf

    movq    -16(%rbp), %rax
    movq    $6, %rsi
    mulq    %rsi
    subq    $5, %rax
    
    movq    $max_path_msg, %rdi
    movq    %rax, %rsi
    call    printf

    jmp     epilogue

# read_file
# Puts the contents of a file into a memory buffer
# Arguments:
#   RDI: file address as wanted by the c fopen() function
#   RSI: space to store file size
read_file:
	pushq   %rbp
	movq    %rsp, %rbp

    pushq   %rsi                        # -8(RBP) now contains file length storage pointer
	subq    $24, %rsp

	movq    $file_mode, %rsi            # File mode = r, read
    call    fopen
	testq   %rax, %rax                  # Test whether pointer is not 0
	jz      file_open_failed
	movq    %rax, -16(%rbp)             # -16(RBP) now contains file pointer

	movq    %rax, %rdi                  # File pointer
	movq    $0, %rsi                    # Offset: 0
	movq    $2, %rdx                    # Origin: 2 (= SEEK_END), apply offset at the end of file
	call    fseek
	testq   %rax, %rax                  # Test whether we properly moved to end of file
	jnz     other_failure

    movq    -16(%rbp), %rdi             # File pointer
	call    ftell
	cmpq    $-1, %rax                   # Check whether file length was properly found
	je      other_failure
	movq    %rax, -24(%rbp)             # -24(RBP) now contains file length

    movq    -16(%rbp), %rdi             # File pointer
	movq    $0, %rsi                    # Offset: 0
	movq    $0, %rdx                    # Origin: 0 (= SEEK_SET), apply offset at the start of file
	call    fseek
	testq   %rax, %rax                  # Test whether we properly moved to start of file
	jnz     other_failure

	movq    -24(%rbp), %rdi             # File length
	incq    %rdi                        # +1 so we can append 0x00
	call    malloc
	test    %rax, %rax                  # Test whether we got a proper pointer back
	jz      other_failure
	movq    %rax, -32(%rbp)             # -32(RBP) now contains memory buffer pointer

	movq    %rax, %rdi                  # Memory buffer
	movq    $1, %rsi                    # Element size
	movq    -24(%rbp), %rdx             # File length (elements to read)
	movq    -16(%rbp), %rcx             # File pointer
	call    fread
	movq    -8(%rbp), %rdi              # File size storage location
	movq    %rax, (%rdi)                # Drop file size location into predetermined spot

	movq    -32(%rbp), %rdi             # Memory buffer
	movb    $0, (%rdi, %rax)            # Add 0x00 to the end of our buffered file

	movq    -16(%rbp), %rdi             # File pointer
	call    fclose

	movq    -32(%rbp), %rax             # Move buffer pointer into RAX

	jmp     epilogue

other_failure:
	movq -16(%rbp), %rdi                # Close file
	call fclose

file_open_failed:
	movq -8(%rbp), %rax
	movq $0, (%rax)                     # File size drop set to 0

	movq $0, %rax                       # nullpointer

    jmp     epilogue

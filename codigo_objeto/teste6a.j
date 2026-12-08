; Codigo objeto gerado a partir de teste6a_corrigido.txt
; Classe da JVM: teste6a (bytecode em teste6a.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  a (int)
;   2  b (int)
;   3  soma (int)
;   4  media (float)
;   5  taxa (float)
;   6  letra (char)
;   7  Scanner do comando read

.class public teste6a
.super java/lang/Object
.source teste6a_corrigido.txt

.method public <init>()V
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 3
    .limit locals 8

    ; inicializacao das variaveis
    iconst_0
    istore 1    ; a
    iconst_0
    istore 2    ; b
    iconst_0
    istore 3    ; soma
    fconst_0
    fstore 4    ; media
    fconst_0
    fstore 5    ; taxa
    iconst_0
    istore 6    ; letra

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 7

    ; linha 10: a = 10
    bipush 10
    istore 1    ; a

    ; linha 11: b = 3
    iconst_3
    istore 2    ; b

    ; linha 12: taxa = 2.5
    ldc 2.5
    fstore 5    ; taxa

    ; linha 13: letra = 'x'
    bipush 120
    istore 6    ; letra

    ; linha 14: soma = a + b - 1
    iload 1    ; a
    iload 2    ; b
    iadd
    iconst_1
    isub
    istore 3    ; soma

    ; linha 15: media = (a + b) / 2.0
    iload 1    ; a
    iload 2    ; b
    iadd
    i2f
    fconst_2
    fdiv
    fstore 4    ; media

    ; linha 16: write ("Resto da divisao: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Resto da divisao: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 17: write (a % b)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 1    ; a
    iload 2    ; b
    irem
    invokevirtual java/io/PrintStream/println(I)V

    ; linha 18: read (a)
    aload 7
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 1    ; a

    ; linha 19: if (a >= b) || (a < 0) then
    iload 1    ; a
    iload 2    ; b
    if_icmpge L2
    iconst_0
    goto L3
L2:
    iconst_1
L3:
    iload 1    ; a
    iconst_0
    if_icmplt L4
    iconst_0
    goto L5
L4:
    iconst_1
L5:
    ior
    ifeq L1

    ; linha 20: soma = a * b
    iload 1    ; a
    iload 2    ; b
    imul
    istore 3    ; soma
    goto L6

    ; else
L1:

    ; linha 22: soma = - b
    iload 2    ; b
    ineg
    istore 3    ; soma
L6:

    ; linha 24: while (a > 0) && (a != b) do
L7:
    iload 1    ; a
    iconst_0
    if_icmpgt L9
    iconst_0
    goto L10
L9:
    iconst_1
L10:
    iload 1    ; a
    iload 2    ; b
    if_icmpne L11
    iconst_0
    goto L12
L11:
    iconst_1
L12:
    iand
    ifeq L8

    ; linha 25: a = a - 1
    iload 1    ; a
    iconst_1
    isub
    istore 1    ; a
    goto L7
L8:

    ; linha 27: repeat
L13:

    ; linha 28: b = b - 1
    iload 2    ; b
    iconst_1
    isub
    istore 2    ; b

    ; linha 29: until (b <= 0)
    iload 2    ; b
    iconst_0
    if_icmple L14
    iconst_0
    goto L15
L14:
    iconst_1
L15:
    ifeq L13

    ; linha 30: if ! (soma == 0) then
    iload 3    ; soma
    iconst_0
    if_icmpeq L17
    iconst_0
    goto L18
L17:
    iconst_1
L18:
    iconst_1
    ixor
    ifeq L16

    ; linha 31: write (media)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 4    ; media
    invokevirtual java/io/PrintStream/println(F)V
L16:

    ; linha 33: write (taxa)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 5    ; taxa
    invokevirtual java/io/PrintStream/println(F)V
    return
.end method

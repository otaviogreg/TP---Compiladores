; Codigo objeto gerado a partir de teste5_corrigido.txt
; Classe da JVM: teste5 (bytecode em teste5.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  a (int)
;   2  b (int)
;   3  c (int)
;   4  maior (int)
;   5  opc (char)
;   6  Scanner do comando read

.class public teste5
.super java/lang/Object
.source teste5_corrigido.txt

.method public <init>()V
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 3
    .limit locals 7

    ; inicializacao das variaveis
    iconst_0
    istore 1    ; a
    iconst_0
    istore 2    ; b
    iconst_0
    istore 3    ; c
    iconst_0
    istore 4    ; maior
    iconst_0
    istore 5    ; opc

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 6

    ; linha 8: repeat
L1:

    ; linha 9: write ("A: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "A: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 10: read (a)
    aload 6
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 1    ; a

    ; linha 11: write ("B: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "B: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 12: read (b)
    aload 6
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 2    ; b

    ; linha 13: write ("C: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "C: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 14: read (c)
    aload 6
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 3    ; c

    ; linha 16: if ((a > b) && (a > c)) then
    iload 1    ; a
    iload 2    ; b
    if_icmpgt L3
    iconst_0
    goto L4
L3:
    iconst_1
L4:
    iload 1    ; a
    iload 3    ; c
    if_icmpgt L5
    iconst_0
    goto L6
L5:
    iconst_1
L6:
    iand
    ifeq L2

    ; linha 17: maior = a
    iload 1    ; a
    istore 4    ; maior
    goto L7

    ; else
L2:

    ; linha 20: if (b > c) then
    iload 2    ; b
    iload 3    ; c
    if_icmpgt L9
    iconst_0
    goto L10
L9:
    iconst_1
L10:
    ifeq L8

    ; linha 21: maior = b
    iload 2    ; b
    istore 4    ; maior
    goto L11

    ; else
L8:

    ; linha 23: maior = c
    iload 3    ; c
    istore 4    ; maior
L11:
L7:

    ; linha 26: write ("Maior valor: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Maior valor: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 27: write (maior)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 4    ; maior
    invokevirtual java/io/PrintStream/println(I)V

    ; linha 28: write (" Continuar?(S/N) ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc " Continuar?(S/N) "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 29: read (opc)
    aload 6
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    iconst_0
    invokevirtual java/lang/String/charAt(I)C
    istore 5    ; opc

    ; linha 30: until ((opc == 'N') || (opc == 'n'))
    iload 5    ; opc
    bipush 78
    if_icmpeq L12
    iconst_0
    goto L13
L12:
    iconst_1
L13:
    iload 5    ; opc
    bipush 110
    if_icmpeq L14
    iconst_0
    goto L15
L14:
    iconst_1
L15:
    ior
    ifeq L1
    return
.end method

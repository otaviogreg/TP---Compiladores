; Codigo objeto gerado a partir de teste3_corrigido.txt
; Classe da JVM: teste3 (bytecode em teste3.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  a (int)
;   2  aux (int)
;   3  b (int)
;   4  Scanner do comando read

.class public teste3
.super java/lang/Object
.source teste3_corrigido.txt

.method public <init>()V
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 3
    .limit locals 5

    ; inicializacao das variaveis
    iconst_0
    istore 1    ; a
    iconst_0
    istore 2    ; aux
    iconst_0
    istore 3    ; b

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 4

    ; linha 6: b = 0
    iconst_0
    istore 3    ; b

    ; linha 7: read (a)
    aload 4
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 1    ; a

    ; linha 8: read (b)
    aload 4
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 3    ; b

    ; linha 9: if (a > b) then
    iload 1    ; a
    iload 3    ; b
    if_icmpgt L2
    iconst_0
    goto L3
L2:
    iconst_1
L3:
    ifeq L1

    ; linha 10: aux = b
    iload 3    ; b
    istore 2    ; aux

    ; linha 11: b = a
    iload 1    ; a
    istore 3    ; b

    ; linha 12: a = aux
    iload 2    ; aux
    istore 1    ; a
L1:

    ; linha 14: write (a)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 1    ; a
    invokevirtual java/io/PrintStream/println(I)V

    ; linha 15: write (b)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 3    ; b
    invokevirtual java/io/PrintStream/println(I)V

    ; linha 17: if (a % 2 == 0) then
    iload 1    ; a
    iconst_2
    irem
    iconst_0
    if_icmpeq L5
    iconst_0
    goto L6
L5:
    iconst_1
L6:
    ifeq L4

    ; linha 18: write ("Par")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Par"
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V
    goto L7

    ; else
L4:

    ; linha 19: write ("Impar")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Impar"
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V
L7:
    return
.end method

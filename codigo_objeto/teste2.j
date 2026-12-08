; Codigo objeto gerado a partir de teste2_corrigido.txt
; Classe da JVM: teste2 (bytecode em teste2.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  a (int)
;   2  b (int)
;   3  c (float)
;   4  d (float)
;   5  _var (float)
;   6  val (float)
;   7  Scanner do comando read

.class public teste2
.super java/lang/Object
.source teste2_corrigido.txt

.method public <init>()V
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 4
    .limit locals 8

    ; inicializacao das variaveis
    iconst_0
    istore 1    ; a
    iconst_0
    istore 2    ; b
    fconst_0
    fstore 3    ; c
    fconst_0
    fstore 4    ; d
    fconst_0
    fstore 5    ; _var
    fconst_0
    fstore 6    ; val

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 7

    ; linha 7: read (a)
    aload 7
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 1    ; a

    ; linha 8: b = a * a
    iload 1    ; a
    iload 1    ; a
    imul
    istore 2    ; b

    ; linha 9: c = b + a / 2 * (35 / b)
    iload 2    ; b
    i2f
    iload 1    ; a
    i2f
    iconst_2
    i2f
    fdiv
    bipush 35
    i2f
    iload 2    ; b
    i2f
    fdiv
    fmul
    fadd
    fstore 3    ; c

    ; linha 10: write (c)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 3    ; c
    invokevirtual java/io/PrintStream/println(F)V

    ; linha 11: val = 34.0
    ldc 34.0
    fstore 6    ; val

    ; linha 12: c = val + 2.2 + a
    fload 6    ; val
    ldc 2.2
    fadd
    iload 1    ; a
    i2f
    fadd
    fstore 3    ; c

    ; linha 13: write (val)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 6    ; val
    invokevirtual java/io/PrintStream/println(F)V
    return
.end method

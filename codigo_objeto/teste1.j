; Codigo objeto gerado a partir de teste1_corrigido.txt
; Classe da JVM: teste1 (bytecode em teste1.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  base (float)
;   2  altura (float)
;   3  perimetro (float)
;   4  area (float)
;   5  a (float)
;   6  Scanner do comando read

.class public teste1
.super java/lang/Object
.source teste1_corrigido.txt

.method public <init>()V
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 3
    .limit locals 7

    ; inicializacao das variaveis
    fconst_0
    fstore 1    ; base
    fconst_0
    fstore 2    ; altura
    fconst_0
    fstore 3    ; perimetro
    fconst_0
    fstore 4    ; area
    fconst_0
    fstore 5    ; a

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 6

    ; linha 9: write ("Entre com a altura do retangulo:")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Entre com a altura do retangulo:"
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 10: read (altura)
    aload 6
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Float/parseFloat(Ljava/lang/String;)F
    fstore 2    ; altura

    ; linha 11: write ("Entre com a base do retangulo:")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Entre com a base do retangulo:"
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 12: read (base)
    aload 6
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Float/parseFloat(Ljava/lang/String;)F
    fstore 1    ; base

    ; linha 14: area = base * altura
    fload 1    ; base
    fload 2    ; altura
    fmul
    fstore 4    ; area

    ; linha 16: perimetro = 2 * base + 2 * altura
    iconst_2
    i2f
    fload 1    ; base
    fmul
    iconst_2
    i2f
    fload 2    ; altura
    fmul
    fadd
    fstore 3    ; perimetro

    ; linha 18: write ("Area: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Area: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 19: write (area)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 4    ; area
    invokevirtual java/io/PrintStream/println(F)V

    ; linha 20: write ("Perímetro: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Perímetro: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 21: write (area)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 4    ; area
    invokevirtual java/io/PrintStream/println(F)V
    return
.end method

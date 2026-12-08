; Codigo objeto gerado a partir de teste6b_corrigido.txt
; Classe da JVM: teste6b (bytecode em teste6b.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  x (int)
;   2  y (int)
;   3  total (int)
;   4  media (float)
;   5  letra (char)
;   6  Scanner do comando read

.class public teste6b
.super java/lang/Object
.source teste6b_corrigido.txt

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
    istore 1    ; x
    iconst_0
    istore 2    ; y
    iconst_0
    istore 3    ; total
    fconst_0
    fstore 4    ; media
    iconst_0
    istore 5    ; letra

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 6

    ; linha 9: x = 5
    iconst_5
    istore 1    ; x

    ; linha 10: y = 2
    iconst_2
    istore 2    ; y

    ; linha 11: total = x + y
    iload 1    ; x
    iload 2    ; y
    iadd
    istore 3    ; total

    ; linha 12: media = total / 2
    iload 3    ; total
    i2f
    iconst_2
    i2f
    fdiv
    fstore 4    ; media

    ; linha 13: letra = 'a'
    bipush 97
    istore 5    ; letra

    ; linha 14: write ("Total: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Total: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 15: write (total)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    iload 3    ; total
    invokevirtual java/io/PrintStream/println(I)V

    ; linha 16: write (media)
    getstatic java/lang/System/out Ljava/io/PrintStream;
    fload 4    ; media
    invokevirtual java/io/PrintStream/println(F)V
    return
.end method

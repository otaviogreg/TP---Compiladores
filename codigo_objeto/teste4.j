; Codigo objeto gerado a partir de teste4_corrigido.txt
; Classe da JVM: teste4 (bytecode em teste4.class)
;
; Variaveis locais do metodo main:
;   0  args (String[])
;   1  pontuacao (int)
;   2  pontuacaoMaxima (int)
;   3  disponibilidade (int)
;   4  pontuacaoMinima (int)
;   5  Scanner do comando read

.class public teste4
.super java/lang/Object
.source teste4_corrigido.txt

.method public <init>()V
    aload_0
    invokespecial java/lang/Object/<init>()V
    return
.end method

.method public static main([Ljava/lang/String;)V
    .limit stack 3
    .limit locals 6

    ; inicializacao das variaveis
    iconst_0
    istore 1    ; pontuacao
    iconst_0
    istore 2    ; pontuacaoMaxima
    iconst_0
    istore 3    ; disponibilidade
    iconst_0
    istore 4    ; pontuacaoMinima

    ; Scanner para o comando read
    new java/util/Scanner
    dup
    getstatic java/lang/System/in Ljava/io/InputStream;
    invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V
    astore 5

    ; linha 9: pontuacaoMinima = 50
    bipush 50
    istore 4    ; pontuacaoMinima

    ; linha 10: pontuacaoMaxima = 100
    bipush 100
    istore 2    ; pontuacaoMaxima

    ; linha 11: write ("Pontuacao do candidato: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Pontuacao do candidato: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 12: read (pontuacao)
    aload 5
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 1    ; pontuacao

    ; linha 13: write ("Disponibilidade do candidato: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Disponibilidade do candidato: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 14: read (disponibilidade)
    aload 5
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 3    ; disponibilidade

    ; linha 16: while ((pontuacao > 0) && (pontuacao <= pontuacaoMaxima)) do
L1:
    iload 1    ; pontuacao
    iconst_0
    if_icmpgt L3
    iconst_0
    goto L4
L3:
    iconst_1
L4:
    iload 1    ; pontuacao
    iload 2    ; pontuacaoMaxima
    if_icmple L5
    iconst_0
    goto L6
L5:
    iconst_1
L6:
    iand
    ifeq L2

    ; linha 17: if ((pontuacao > pontuacaoMinima) && (disponibilidade == 1)) then
    iload 1    ; pontuacao
    iload 4    ; pontuacaoMinima
    if_icmpgt L8
    iconst_0
    goto L9
L8:
    iconst_1
L9:
    iload 3    ; disponibilidade
    iconst_1
    if_icmpeq L10
    iconst_0
    goto L11
L10:
    iconst_1
L11:
    iand
    ifeq L7

    ; linha 18: write ("Candidato aprovado. ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Candidato aprovado. "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V
    goto L12

    ; else
L7:

    ; linha 20: write ("Candidato reprovado. ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Candidato reprovado. "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V
L12:

    ; linha 23: write ("Pontuacao do candidato: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Pontuacao do candidato: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 24: read (pontuacao)
    aload 5
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 1    ; pontuacao

    ; linha 25: write ("Disponibilidade do candidato: ")
    getstatic java/lang/System/out Ljava/io/PrintStream;
    ldc "Disponibilidade do candidato: "
    invokevirtual java/io/PrintStream/print(Ljava/lang/String;)V

    ; linha 26: read (disponibilidade)
    aload 5
    invokevirtual java/util/Scanner/next()Ljava/lang/String;
    invokestatic java/lang/Integer/parseInt(Ljava/lang/String;)I
    istore 3    ; disponibilidade
    goto L1
L2:
    return
.end method

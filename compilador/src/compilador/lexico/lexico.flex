package compilador.lexico;
import compilador.sintactico.sym;
import compilador.sintactico.ErrorRecovery;
%%

%class Lexer
%unicode
%cup
%line
%column
%public

%{
  private java.io.PrintWriter tokensOut;
  public Lexer(java.io.Reader r, java.io.PrintWriter out) {
      this(r);
      tokensOut = out;
  }



  private ErrorRecovery errorRecovery;

public void setErrorRecovery(ErrorRecovery er) {
    this.errorRecovery = er;
}

private void lexicalError(String message) {
    if (errorRecovery != null) {
        errorRecovery.reportLexicalError(message, yyline + 1, yycolumn + 1);
    } else {
        System.err.println("Lexical error at line " + (yyline + 1) +
                         ", column " + (yycolumn + 1) + ": " + message);
    }
}
%}

DIGIT = [0-9]
ID = [a-zA-Z_][a-zA-Z0-9_]* //ID = [a-zA-Z][a-zA-Z0-9]*

CHARLIT     = '([^'\\]|\\[ntr'\\])'

/* Comments */
COMMENT     = "//".*
BLOCK_COMMENT = "/*" [^*] ~"*/" | "/*" "*"+ "/"
WHITESPACE  = [ \t\r\n]+

%%
/* Keywords */
"main"       { tokensOut.println("MAIN"); return new java_cup.runtime.Symbol(sym.MAIN, yyline + 1, yycolumn + 1); }
"while"      { tokensOut.println("WHILE"); return new java_cup.runtime.Symbol(sym.WHILE, yyline + 1, yycolumn + 1); }
"if"         { tokensOut.println("IF"); return new java_cup.runtime.Symbol(sym.IF, yyline + 1, yycolumn + 1); }
"else"       { tokensOut.println("ELSE"); return new java_cup.runtime.Symbol(sym.ELSE, yyline + 1, yycolumn + 1); }
"for"        { tokensOut.println("FOR"); return new java_cup.runtime.Symbol(sym.FOR, yyline + 1, yycolumn + 1); }
"pikachu"   { tokensOut.println("PIKA"); return new java_cup.runtime.Symbol(sym.PIKA, yyline + 1, yycolumn + 1); }
"pika"       { tokensOut.println("PIKA"); return new java_cup.runtime.Symbol(sym.PIKA, yyline + 1, yycolumn + 1); }
"return"     { tokensOut.println("RETURN"); return new java_cup.runtime.Symbol(sym.RETURN, yyline + 1, yycolumn + 1); }
"const"      { tokensOut.println("CONST"); return new java_cup.runtime.Symbol(sym.CONST, yyline + 1, yycolumn + 1); }


/* Tipos de datos */
"int"        { tokensOut.println("INT"); return new java_cup.runtime.Symbol(sym.INT, yyline + 1, yycolumn + 1); }
"float"      { tokensOut.println("FLOAT"); return new java_cup.runtime.Symbol(sym.FLOAT, yyline + 1, yycolumn + 1); }
"boolbasur"  { tokensOut.println("BOOL"); return new java_cup.runtime.Symbol(sym.BOOL, yyline + 1, yycolumn + 1); }
"bool"       { tokensOut.println("BOOL"); return new java_cup.runtime.Symbol(sym.BOOL, yyline + 1, yycolumn + 1); }
"charmander" { tokensOut.println("CHAR"); return new java_cup.runtime.Symbol(sym.CHAR, yyline + 1, yycolumn + 1); }
"char"       { tokensOut.println("CHAR"); return new java_cup.runtime.Symbol(sym.CHAR, yyline + 1, yycolumn + 1); }
"void"       { tokensOut.println("VOID"); return new java_cup.runtime.Symbol(sym.VOID, yyline + 1, yycolumn + 1); }


/* I/O */
"INPUT"     { tokensOut.println("INPUT"); return new java_cup.runtime.Symbol(sym.INPUT, yyline + 1, yycolumn + 1); }
"OUTPUT"    { tokensOut.println("OUTPUT"); return new java_cup.runtime.Symbol(sym.OUTPUT, yyline + 1, yycolumn + 1); }

/* Operators */
// NUEVO
"&&"   { tokensOut.println("AND"); return new java_cup.runtime.Symbol(sym.AND, yyline + 1, yycolumn + 1); }
"||"   { tokensOut.println("OR"); return new java_cup.runtime.Symbol(sym.OR, yyline + 1, yycolumn + 1); }

"+"          { tokensOut.println("PLUS"); return new java_cup.runtime.Symbol(sym.PLUS, yyline + 1, yycolumn + 1); }
"-"          { tokensOut.println("MINUS"); return new java_cup.runtime.Symbol(sym.MINUS, yyline + 1, yycolumn + 1); }
"*"          { tokensOut.println("MULT"); return new java_cup.runtime.Symbol(sym.MULT, yyline + 1, yycolumn + 1); }
"/"          { tokensOut.println("DIV"); return new java_cup.runtime.Symbol(sym.DIV, yyline + 1, yycolumn + 1); }
"="          { tokensOut.println("ASSIGN"); return new java_cup.runtime.Symbol(sym.ASSIGN, yyline + 1, yycolumn + 1); }
"<"          { tokensOut.println("LT"); return new java_cup.runtime.Symbol(sym.LT, yyline + 1, yycolumn + 1); }
">"          { tokensOut.println("GT"); return new java_cup.runtime.Symbol(sym.GT, yyline + 1, yycolumn + 1); }
"=="         { tokensOut.println("EQ"); return new java_cup.runtime.Symbol(sym.EQ, yyline + 1, yycolumn + 1); }
"!="         { tokensOut.println("NEQ"); return new java_cup.runtime.Symbol(sym.NEQ, yyline + 1, yycolumn + 1); }

/* Delimiters */
";"          { tokensOut.println("SEMI"); return new java_cup.runtime.Symbol(sym.SEMI, yyline + 1, yycolumn + 1); }
","          { tokensOut.println("COMMA"); return new java_cup.runtime.Symbol(sym.COMMA, yyline + 1, yycolumn + 1); }
"("          { tokensOut.println("LPAREN"); return new java_cup.runtime.Symbol(sym.LPAREN, yyline + 1, yycolumn + 1); }
")"          { tokensOut.println("RPAREN"); return new java_cup.runtime.Symbol(sym.RPAREN, yyline + 1, yycolumn + 1); }
"{"          { tokensOut.println("LBRACE"); return new java_cup.runtime.Symbol(sym.LBRACE, yyline + 1, yycolumn + 1); }
"}"          { tokensOut.println("RBRACE"); return new java_cup.runtime.Symbol(sym.RBRACE, yyline + 1, yycolumn + 1); }
"["          { tokensOut.println("LBRACKET"); return new java_cup.runtime.Symbol(sym.LBRACKET, yyline + 1, yycolumn + 1); }
"]"          { tokensOut.println("RBRACKET"); return new java_cup.runtime.Symbol(sym.RBRACKET, yyline + 1, yycolumn + 1); }

/* Para arrays */
"new"        { tokensOut.println("NEW"); return new java_cup.runtime.Symbol(sym.NEW, yyline + 1, yycolumn + 1); }

/* bools */
"true"       { tokensOut.println("BVAL(true)"); return new java_cup.runtime.Symbol(sym.BVAL, yyline + 1, yycolumn + 1, true); }
"false"      { tokensOut.println("BVAL(false)"); return new java_cup.runtime.Symbol(sym.BVAL, yyline + 1, yycolumn + 1, false); }

/* Numeric literals */
{DIGIT}+"."{DIGIT}+   { tokensOut.println("FNUM(" + yytext() + ")"); return new java_cup.runtime.Symbol(sym.FNUM, yyline + 1, yycolumn + 1, Float.parseFloat(yytext())); }
{DIGIT}+             { tokensOut.println("NUM(" + yytext() + ")"); return new java_cup.runtime.Symbol(sym.NUM, yyline + 1, yycolumn + 1, Integer.parseInt(yytext())); }

{CHARLIT} { 
            String text = yytext();
            char value;
            if (text.charAt(1) == '\\') {
                // Escape sequence
                switch (text.charAt(2)) {
                    case 'n': value = '\n'; break;
                    case 't': value = '\t'; break;
                    case 'r': value = '\r'; break;
                    case '\'': value = '\''; break;
                    case '\\': value = '\\'; break;
                    default: value = text.charAt(2);
                }
            } else {
                value = text.charAt(1);
            }
            tokensOut.println("CHARLIT(" + value + ")");
            return new java_cup.runtime.Symbol(sym.CHARLIT, yyline + 1, yycolumn + 1, value);
          }

/* ID */
{ID}                 { tokensOut.println("ID(" + yytext() + ")"); return new java_cup.runtime.Symbol(sym.ID, yyline + 1, yycolumn + 1, yytext()); }


/* Los comentarios pueden ser: como los de java d euna línea o varias y nos saltamos espacios en blanco */
{COMMENT}       { /* ignore */ }
{BLOCK_COMMENT} { /* ignore */ } 
{WHITESPACE}    { /* ignore */ }

.            { lexicalError("Illegal character: '" + yytext() + "' (ASCII " + (int)yytext().charAt(0) + ")"); }
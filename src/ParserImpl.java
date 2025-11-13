public class ParserImpl extends Parser {

    /*
     * Implements a recursive-descent parser for the following CFG:
     * 
     * T -> F AddOp T              { if ($2.type == TokenType.PLUS) { $$ = new PlusExpr($1,$3); } else { $$ = new MinusExpr($1, $3); } }
     * T -> F                      { $$ = $1; }
     * F -> Lit MulOp F            { if ($2.type == TokenType.TIMES) { $$ = new TimesExpr($1,$3); } else { $$ = new DivExpr($1, $3); } }
     * F -> Lit                    { $$ = $1; }
     * Lit -> NUM                  { $$ = new FloatExpr(Float.parseFloat($1.lexeme)); }
     * Lit -> LPAREN T RPAREN      { $$ = $2; }
     * AddOp -> PLUS               { $$ = $1; }
     * AddOp -> MINUS              { $$ = $1; }
     * MulOp -> TIMES              { $$ = $1; }
     * MulOp -> DIV                { $$ = $1; }
     */
    @Override
    public Expr do_parse() throws Exception {
        Expr result = parseT();
        // 解析完 T 之后，应该没有多余 token
        if (tokens != null) {
            throw new Exception("Extra tokens after parsing expression");
        }
        return result;
    }

    // T -> F AddOp T | F
    private Expr parseT() throws Exception {
        Expr left = parseF();

        if (peek(TokenType.PLUS, 0) || peek(TokenType.MINUS, 0)) {
            TokenType opType = tokens.elem.ty;
            if (opType == TokenType.PLUS) {
                consume(TokenType.PLUS);
            } else {
                consume(TokenType.MINUS);
            }
            Expr right = parseT();
            if (opType == TokenType.PLUS) {
                return new PlusExpr(left, right);
            } else {
                return new MinusExpr(left, right);
            }
        }

        return left;
    }

    // F -> Lit MulOp F | Lit
    private Expr parseF() throws Exception {
        Expr left = parseLit();

        if (peek(TokenType.TIMES, 0) || peek(TokenType.DIV, 0)) {
            TokenType opType = tokens.elem.ty;
            if (opType == TokenType.TIMES) {
                consume(TokenType.TIMES);
            } else {
                consume(TokenType.DIV);
            }
            Expr right = parseF();
            if (opType == TokenType.TIMES) {
                return new TimesExpr(left, right);
            } else {
                return new DivExpr(left, right);
            }
        }

        return left;
    }

    // Lit -> NUM | LPAREN T RPAREN
    private Expr parseLit() throws Exception {
        if (peek(TokenType.NUM, 0)) {
            Token numTok = consume(TokenType.NUM);
            float value = Float.parseFloat(numTok.lexeme);
            return new FloatExpr(value);
        } else if (peek(TokenType.LPAREN, 0)) {
            consume(TokenType.LPAREN);
            Expr inner = parseT();
            if (!peek(TokenType.RPAREN, 0)) {
                throw new Exception("Expected ')'");
            }
            consume(TokenType.RPAREN);
            return inner;
        } else {
            throw new Exception("Unexpected token while parsing literal");
        }
    }
}

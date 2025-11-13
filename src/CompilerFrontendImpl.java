public class CompilerFrontendImpl extends CompilerFrontend {
    public CompilerFrontendImpl() {
        super();
    }

    public CompilerFrontendImpl(boolean debug_) {
        super(debug_);
    }

    /*
     * Initializes the local field "lex" to be equal to the desired lexer.
     * The desired lexer has the following specification:
     * 
     * NUM: [0-9]*\.[0-9]+
     * PLUS: \+
     * MINUS: -
     * TIMES: \*
     * DIV: /
     * WHITE_SPACE (' '|\n|\r|\t)*
     */
    @Override
    protected void init_lexer() {
        // 创建一个新的 lexer
        lex = new LexerImpl();

        /*
         * NUM: [0-9]*\.[0-9]+
         * 状态设计：
         *  0 - 起始，点前可选数字
         *  1 - 已经看到至少一个点前数字
         *  2 - 刚读到小数点，要求后面至少一个数字
         *  3 - 已经看到至少一个点后的数字（接受态）
         */
        Automaton a_num = new AutomatonImpl();
        a_num.addState(0, true, false);
        a_num.addState(1, false, false);
        a_num.addState(2, false, false);
        a_num.addState(3, false, true);

        // 点前的 0 个或多个数字，和点后的数字循环
        for (char c = '0'; c <= '9'; c++) {
            a_num.addTransition(0, c, 1); // 第一个数字
            a_num.addTransition(1, c, 1); // 后续数字
        }

        // 小数点，可以在 0 后直接点（.02），也可以在 1 后点（100.0）
        a_num.addTransition(0, '.', 2);
        a_num.addTransition(1, '.', 2);

        // 小数点之后至少一个数字，然后可以继续读数字
        for (char c = '0'; c <= '9'; c++) {
            a_num.addTransition(2, c, 3); // 第一个小数位
            a_num.addTransition(3, c, 3); // 后续小数位
        }

        lex.add_automaton(TokenType.NUM, a_num);

        // PLUS: '+'
        Automaton a_plus = new AutomatonImpl();
        a_plus.addState(0, true, false);
        a_plus.addState(1, false, true);
        a_plus.addTransition(0, '+', 1);
        lex.add_automaton(TokenType.PLUS, a_plus);

        // MINUS: '-'
        Automaton a_minus = new AutomatonImpl();
        a_minus.addState(0, true, false);
        a_minus.addState(1, false, true);
        a_minus.addTransition(0, '-', 1);
        lex.add_automaton(TokenType.MINUS, a_minus);

        // TIMES: '*'
        Automaton a_times = new AutomatonImpl();
        a_times.addState(0, true, false);
        a_times.addState(1, false, true);
        a_times.addTransition(0, '*', 1);
        lex.add_automaton(TokenType.TIMES, a_times);

        // DIV: '/'
        Automaton a_div = new AutomatonImpl();
        a_div.addState(0, true, false);
        a_div.addState(1, false, true);
        a_div.addTransition(0, '/', 1);
        lex.add_automaton(TokenType.DIV, a_div);

        // LPAREN: '('
        Automaton a_lparen = new AutomatonImpl();
        a_lparen.addState(0, true, false);
        a_lparen.addState(1, false, true);
        a_lparen.addTransition(0, '(', 1);
        lex.add_automaton(TokenType.LPAREN, a_lparen);

        // RPAREN: ')'
        Automaton a_rparen = new AutomatonImpl();
        a_rparen.addState(0, true, false);
        a_rparen.addState(1, false, true);
        a_rparen.addTransition(0, ')', 1);
        lex.add_automaton(TokenType.RPAREN, a_rparen);

        // WHITE_SPACE: (' ' | '\n' | '\r' | '\t')+
        Automaton a_ws = new AutomatonImpl();
        a_ws.addState(0, true, false);
        a_ws.addState(1, false, true);

        char[] wsChars = new char[] { ' ', '\n', '\r', '\t' };
        for (char c : wsChars) {
            a_ws.addTransition(0, c, 1);
            a_ws.addTransition(1, c, 1);
        }

        lex.add_automaton(TokenType.WHITE_SPACE, a_ws);
    }

}

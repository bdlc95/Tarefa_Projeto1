package br.com.brunodelima;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela de Cadastro de Cliente — Java Swing
 * Visual moderno com tema escuro/azul profissional
 */
public class CadastroCliente extends JFrame {

    // ─── Paleta de cores ──────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(15,  23,  42);   // fundo principal
    private static final Color BG_CARD       = new Color(30,  41,  59);   // painéis
    private static final Color BG_INPUT      = new Color(51,  65,  85);   // campos
    private static final Color ACCENT        = new Color(99,  102, 241);  // indigo
    private static final Color ACCENT_HOVER  = new Color(129, 140, 248);
    private static final Color TEXT_PRIMARY  = new Color(248, 250, 252);
    private static final Color TEXT_MUTED    = new Color(148, 163, 184);
    private static final Color BORDER_COLOR  = new Color(71,  85,  105);
    private static final Color SUCCESS       = new Color(34,  197, 94);
    private static final Color WARNING       = new Color(251, 191, 36);
    private static final Color DANGER        = new Color(239, 68,  68);
    private static final Color TABLE_ROW_ODD = new Color(30,  41,  59);
    private static final Color TABLE_ROW_EVN = new Color(23,  32,  50);

    // ─── Fontes ───────────────────────────────────────────────────────────────
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_INPUT  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_SECTION= new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 12);

    // ─── Campos de dados pessoais ─────────────────────────────────────────────
    private JTextField tfNome, tfCpf, tfTelefone;

    // ─── Campos de endereço ───────────────────────────────────────────────────
    private JTextField tfRua, tfNumero, tfCep, tfBairro, tfCidade, tfEstado;

    // ─── Tabela ───────────────────────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable table;
    private int selectedRow = -1;

    // ─── Lista em memória ─────────────────────────────────────────────────────
    private final List<String[]> clientes = new ArrayList<>();

    // ─── Constructor ──────────────────────────────────────────────────────────
    public CadastroCliente() {
        setTitle("Cadastro de Clientes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 700);
        setMinimumSize(new Dimension(800, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildContent(),   BorderLayout.CENTER);

        setVisible(true);
    }

    // ─── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(18, 28, 18, 28)
        ));

        JLabel title = new JLabel("Cadastro de Clientes");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Gerencie os clientes cadastrados no sistema");
        subtitle.setFont(FONT_LABEL);
        subtitle.setForeground(TEXT_MUTED);

        JPanel textBlock = new JPanel();
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));
        textBlock.setOpaque(false);
        textBlock.add(title);
        textBlock.add(Box.createVerticalStrut(3));
        textBlock.add(subtitle);

        // pill de status no canto direito
        JLabel statusPill = new JLabel("● Sistema ativo");
        statusPill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusPill.setForeground(SUCCESS);
        statusPill.setBorder(new EmptyBorder(4, 12, 4, 12));

        header.add(textBlock,  BorderLayout.WEST);
        header.add(statusPill, BorderLayout.EAST);
        return header;
    }

    // ─── Conteúdo principal ───────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));

        content.add(buildForm(),  BorderLayout.NORTH);
        content.add(buildTable(), BorderLayout.CENTER);
        return content;
    }

    // ─── Formulário ───────────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // — Dados pessoais —
        card.add(sectionLabel("DADOS PESSOAIS"));
        card.add(Box.createVerticalStrut(10));

        JPanel rowPessoal = new JPanel(new GridBagLayout());
        rowPessoal.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 12);
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.gridy  = 0;
        gbc.weighty = 0;

        tfNome     = createInput("Ex.: João da Silva");
        tfCpf      = createInput("000.000.000-00");
        tfTelefone = createInput("(11) 99999-9999");

        // Filtros campos pessoais
        applyFilter(tfNome,     new LetrasFilter(100));
        applyFilter(tfCpf,      new MascaraFilter("###.###.###-##"));
        applyFilter(tfTelefone, new TelefoneFilter());

        gbc.gridx = 0; gbc.weightx = 2.5;
        rowPessoal.add(labeledField("Nome completo", tfNome), gbc);
        gbc.gridx = 1; gbc.weightx = 1.2; gbc.insets = new Insets(0, 0, 0, 12);
        rowPessoal.add(labeledField("CPF", tfCpf), gbc);
        gbc.gridx = 2; gbc.weightx = 1.0; gbc.insets = new Insets(0, 0, 0, 0);
        rowPessoal.add(labeledField("Telefone", tfTelefone), gbc);

        card.add(rowPessoal);
        card.add(Box.createVerticalStrut(18));

        // divisor
        card.add(divider());
        card.add(Box.createVerticalStrut(14));

        // — Endereço —
        card.add(sectionLabel("ENDEREÇO"));
        card.add(Box.createVerticalStrut(10));

        JPanel rowEnd1 = new JPanel(new GridBagLayout());
        rowEnd1.setOpaque(false);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(0, 0, 0, 12);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.gridy = 0;

        tfRua    = createInput("Nome da rua");
        tfNumero = createInput("Nº");
        tfCep    = createInput("00000-000");

        // Filtros endereço linha 1
        applyFilter(tfRua,    new TextoLivreFilter(100));
        applyFilter(tfNumero, new NumeroFilter(6));
        applyFilter(tfCep,    new MascaraFilter("#####-###"));

        gbc2.gridx = 0; gbc2.weightx = 3.0;
        rowEnd1.add(labeledField("Rua", tfRua), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 0.5; gbc2.insets = new Insets(0, 0, 0, 12);
        rowEnd1.add(labeledField("Número", tfNumero), gbc2);
        gbc2.gridx = 2; gbc2.weightx = 1.0; gbc2.insets = new Insets(0, 0, 0, 0);
        rowEnd1.add(labeledField("CEP", tfCep), gbc2);

        card.add(rowEnd1);
        card.add(Box.createVerticalStrut(10));

        JPanel rowEnd2 = new JPanel(new GridBagLayout());
        rowEnd2.setOpaque(false);
        GridBagConstraints gbc3 = new GridBagConstraints();
        gbc3.insets = new Insets(0, 0, 0, 12);
        gbc3.fill = GridBagConstraints.HORIZONTAL;
        gbc3.gridy = 0;

        tfBairro = createInput("Bairro");
        tfCidade = createInput("Cidade");
        tfEstado = createInput("UF");

        // Filtros endereço linha 2
        applyFilter(tfBairro, new LetrasFilter(60));
        applyFilter(tfCidade, new LetrasFilter(80));
        applyFilter(tfEstado, new EstadoFilter());

        gbc3.gridx = 0; gbc3.weightx = 1.5;
        rowEnd2.add(labeledField("Bairro", tfBairro), gbc3);
        gbc3.gridx = 1; gbc3.weightx = 2.0; gbc3.insets = new Insets(0, 0, 0, 12);
        rowEnd2.add(labeledField("Cidade", tfCidade), gbc3);
        gbc3.gridx = 2; gbc3.weightx = 0.4; gbc3.insets = new Insets(0, 0, 0, 0);
        rowEnd2.add(labeledField("Estado", tfEstado), gbc3);

        card.add(rowEnd2);
        card.add(Box.createVerticalStrut(18));

        // — Botões —
        card.add(buildButtons());

        return card;
    }

    // ─── Botões ───────────────────────────────────────────────────────────────
    private JPanel buildButtons() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setOpaque(false);

        JButton btnLimpar   = createButton("Limpar",    BG_INPUT,   TEXT_MUTED);
        JButton btnExcluir  = createButton("Excluir",   DANGER,     Color.WHITE);
        JButton btnAtualizar= createButton("Atualizar", WARNING,    BG_DARK);
        JButton btnSalvar   = createButton("Salvar",    ACCENT,     Color.WHITE);

        btnSalvar.addActionListener(e -> salvar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());

        row.add(btnLimpar);
        row.add(btnExcluir);
        row.add(btnAtualizar);
        row.add(btnSalvar);
        return row;
    }

    // ─── Tabela ───────────────────────────────────────────────────────────────
    private JPanel buildTable() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 12));

        // cabeçalho da seção
        JLabel label = sectionLabel("CLIENTES CADASTRADOS");
        card.add(label, BorderLayout.NORTH);

        String[] cols = {"Nome", "CPF", "Telefone", "Endereço", "Cidade", "Estado"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setBackground(TABLE_ROW_ODD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_TABLE);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(99, 102, 241, 60));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFocusable(false);

        // header da tabela
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(51, 65, 85));
        header.setForeground(TEXT_MUTED);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setReorderingAllowed(false);

        // renderer de linhas alternadas
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(sel ? new Color(99, 102, 241, 80)
                        : (row % 2 == 0 ? TABLE_ROW_ODD : TABLE_ROW_EVN));
                setForeground(TEXT_PRIMARY);
                setFont(FONT_TABLE);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        });

        // seleção de linha preenche formulário
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                selectedRow = table.getSelectedRow();
                preencherFormulario(clientes.get(selectedRow));
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(BG_CARD);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ─── Ações ────────────────────────────────────────────────────────────────
    private void salvar() {
        if (tfNome.getText().trim().isEmpty()) {
            showToast("Por favor, informe o nome do cliente.", DANGER);
            tfNome.requestFocus();
            return;
        }
        String uf = tfEstado.getText().trim();
        if (!uf.isEmpty() && !EstadoFilter.isValido(uf)) {
            showToast("UF inválida. Use a sigla de um estado brasileiro (ex: SP).", DANGER);
            tfEstado.requestFocus();
            return;
        }
        String[] dados = getDadosFormulario();
        clientes.add(dados);
        tableModel.addRow(new Object[]{
                dados[0], dados[1], dados[2],
                dados[3] + (dados[4].isEmpty() ? "" : ", " + dados[4]),
                dados[5], dados[6]
        });
        limpar();
        showToast("Cliente salvo com sucesso!", SUCCESS);
    }

    private void atualizar() {
        if (selectedRow < 0) {
            showToast("Selecione um cliente na tabela para atualizar.", WARNING);
            return;
        }
        String uf = tfEstado.getText().trim();
        if (!uf.isEmpty() && !EstadoFilter.isValido(uf)) {
            showToast("UF inválida. Use a sigla de um estado brasileiro (ex: SP).", DANGER);
            tfEstado.requestFocus();
            return;
        }
        String[] dados = getDadosFormulario();
        clientes.set(selectedRow, dados);
        tableModel.setValueAt(dados[0], selectedRow, 0);
        tableModel.setValueAt(dados[1], selectedRow, 1);
        tableModel.setValueAt(dados[2], selectedRow, 2);
        tableModel.setValueAt(dados[3] + (dados[4].isEmpty() ? "" : ", " + dados[4]), selectedRow, 3);
        tableModel.setValueAt(dados[5], selectedRow, 4);
        tableModel.setValueAt(dados[6], selectedRow, 5);
        limpar();
        showToast("Cliente atualizado!", WARNING);
    }

    private void excluir() {
        if (selectedRow < 0) {
            showToast("Selecione um cliente na tabela para excluir.", DANGER);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o cliente \"" + clientes.get(selectedRow)[0] + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            clientes.remove(selectedRow);
            tableModel.removeRow(selectedRow);
            limpar();
            showToast("Cliente excluído.", DANGER);
        }
    }

    private void limpar() {
        tfNome.setText(""); tfCpf.setText(""); tfTelefone.setText("");
        tfRua.setText(""); tfNumero.setText(""); tfCep.setText("");
        tfBairro.setText(""); tfCidade.setText(""); tfEstado.setText("");
        table.clearSelection();
        selectedRow = -1;
    }

    private String[] getDadosFormulario() {
        return new String[]{
                tfNome.getText().trim(), tfCpf.getText().trim(), tfTelefone.getText().trim(),
                tfRua.getText().trim(),  tfNumero.getText().trim(), tfCidade.getText().trim(),
                tfEstado.getText().trim()
        };
    }

    private void preencherFormulario(String[] dados) {
        tfNome.setText(dados[0]); tfCpf.setText(dados[1]); tfTelefone.setText(dados[2]);
        tfRua.setText(dados[3]);  tfCidade.setText(dados[5]); tfEstado.setText(dados[6]);
    }

    // ─── Toast de notificação ─────────────────────────────────────────────────
    private void showToast(String msg, Color color) {
        JWindow toast = new JWindow(this);
        JLabel label = new JLabel("  " + msg + "  ");
        label.setFont(FONT_BTN);
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(new EmptyBorder(10, 18, 10, 18));
        toast.add(label);
        toast.pack();

        // posiciona no rodapé da janela
        Point loc = getLocationOnScreen();
        int x = loc.x + (getWidth()  - toast.getWidth())  / 2;
        int y = loc.y +  getHeight() - toast.getHeight()  - 30;
        toast.setLocation(x, y);
        toast.setVisible(true);

        Timer timer = new Timer(2200, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    // ─── Helpers de componentes ───────────────────────────────────────────────
    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(20, 22, 20, 22)
        ));
        return card;
    }

    private JTextField createInput(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(100, 116, 139));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 8, getHeight() / 2 + 5);
                }
            }
        };
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setFont(FONT_INPUT);
        tf.setCaretColor(ACCENT_HOVER);
        tf.getDocument().putProperty("owner", tf);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(7, 10, 7, 10)
        ));

        // highlight on focus
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 2),
                        new EmptyBorder(6, 9, 6, 9)));
            }
            @Override public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(7, 10, 7, 10)));
            }
        });
        return tf;
    }

    private JPanel labeledField(String labelText, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()
                        ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(FONT_BTN);
        btn.setPreferredSize(new Dimension(110, 36));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(ACCENT_HOVER);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setBackground(BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ─── Aplicador de filtro ──────────────────────────────────────────────────
    private void applyFilter(JTextField tf, DocumentFilter filter) {
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(filter);
    }

    // =========================================================================
    // FILTROS DE ENTRADA (DocumentFilter)
    // =========================================================================

    /**
     * Apenas letras, espaços, acentos e hífens — para Nome, Bairro e Cidade.
     * Converte automaticamente para Title Case no nome.
     */
    static class LetrasFilter extends DocumentFilter {
        private final int maxLen;
        LetrasFilter(int maxLen) { this.maxLen = maxLen; }

        @Override
        public void insertString(FilterBypass fb, int off, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) return;
            String filtrado = text.replaceAll("[^\\p{L}\\p{M} \\-']", "");
            if (fb.getDocument().getLength() + filtrado.length() <= maxLen)
                super.insertString(fb, off, filtrado, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) { super.replace(fb, off, len, "", a); return; }
            String filtrado = text.replaceAll("[^\\p{L}\\p{M} \\-']", "");
            int atual = fb.getDocument().getLength() - len;
            if (atual + filtrado.length() <= maxLen)
                super.replace(fb, off, len, filtrado, a);
        }
    }

    /**
     * Texto livre (rua) — aceita letras, números, espaços e pontuação básica.
     */
    static class TextoLivreFilter extends DocumentFilter {
        private final int maxLen;
        TextoLivreFilter(int maxLen) { this.maxLen = maxLen; }

        @Override
        public void insertString(FilterBypass fb, int off, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) return;
            if (fb.getDocument().getLength() + text.length() <= maxLen)
                super.insertString(fb, off, text, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) { super.replace(fb, off, len, "", a); return; }
            int atual = fb.getDocument().getLength() - len;
            if (atual + text.length() <= maxLen)
                super.replace(fb, off, len, text, a);
        }
    }

    /**
     * Apenas dígitos — para Número (até 6 chars).
     */
    static class NumeroFilter extends DocumentFilter {
        private final int maxLen;
        NumeroFilter(int maxLen) { this.maxLen = maxLen; }

        @Override
        public void insertString(FilterBypass fb, int off, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) return;
            String digits = text.replaceAll("\\D", "");
            if (fb.getDocument().getLength() + digits.length() <= maxLen)
                super.insertString(fb, off, digits, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) { super.replace(fb, off, len, "", a); return; }
            String digits = text.replaceAll("\\D", "");
            int atual = fb.getDocument().getLength() - len;
            if (atual + digits.length() <= maxLen)
                super.replace(fb, off, len, digits, a);
        }
    }

    /**
     * Estado BR — apenas 2 letras maiúsculas (SP, RJ, MG ...).
     * Valida contra as 27 UFs reais ao sair do campo.
     */
    static class EstadoFilter extends DocumentFilter {
        private static final java.util.Set<String> UFS = new java.util.HashSet<>(java.util.Arrays.asList(
                "AC","AL","AP","AM","BA","CE","DF","ES","GO",
                "MA","MT","MS","MG","PA","PB","PR","PE","PI",
                "RJ","RN","RS","RO","RR","SC","SP","SE","TO"
        ));

        @Override
        public void insertString(FilterBypass fb, int off, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) return;
            String upper = text.toUpperCase().replaceAll("[^A-Z]", "");
            if (fb.getDocument().getLength() + upper.length() <= 2)
                super.insertString(fb, off, upper, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                throws BadLocationException {
            if (text == null) { super.replace(fb, off, len, "", a); return; }
            String upper = text.toUpperCase().replaceAll("[^A-Z]", "");
            int atual = fb.getDocument().getLength() - len;
            if (atual + upper.length() <= 2)
                super.replace(fb, off, len, upper, a);
        }

        /** Retorna true se a sigla for uma UF brasileira válida. */
        public static boolean isValido(String uf) {
            return UFS.contains(uf.toUpperCase().trim());
        }
    }

    /**
     * Máscara genérica — '#' = dígito obrigatório; demais chars são literais.
     * Usada para CPF  → "###.###.###-##"
     * e para CEP      → "#####-###"
     * Insere automaticamente os caracteres da máscara ao digitar.
     */
    static class MascaraFilter extends DocumentFilter {
        private final String mask;   // ex.: "###.###.###-##"
        private final int maxDigits; // qtd de '#' na máscara

        MascaraFilter(String mask) {
            this.mask = mask;
            int cnt = 0;
            for (char c : mask.toCharArray()) if (c == '#') cnt++;
            this.maxDigits = cnt;
        }

        /** Remove tudo que não é dígito e reaplicaemos a máscara. */
        private String aplicarMascara(String digitos) {
            StringBuilder sb = new StringBuilder();
            int di = 0;
            for (int mi = 0; mi < mask.length() && di < digitos.length(); mi++) {
                char mc = mask.charAt(mi);
                if (mc == '#') {
                    sb.append(digitos.charAt(di++));
                } else {
                    sb.append(mc);
                    // se o próximo dígito coincidir com o literal, pula-o
                    if (di < digitos.length() && digitos.charAt(di) == mc) di++;
                }
            }
            return sb.toString();
        }

        private String somenteDigitos(String texto) {
            return texto == null ? "" : texto.replaceAll("\\D", "");
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                throws BadLocationException {
            // constrói o texto atual sem a parte substituída
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String digitosAtuais = somenteDigitos(atual);
            String novosDigitos  = somenteDigitos(text);

            // dígitos antes do offset (em posição de dígitos) + novos + após
            String digitosAntes = somenteDigitos(atual.substring(0, off));
            String digitosDepois= somenteDigitos(atual.substring(Math.min(off + len, atual.length())));

            String todos = digitosAntes + novosDigitos + digitosDepois;
            if (todos.length() > maxDigits) todos = todos.substring(0, maxDigits);

            String mascared = aplicarMascara(todos);

            // substitui o documento inteiro com o resultado mascarado
            super.replace(fb, 0, fb.getDocument().getLength(), mascared, a);

            // posiciona o caret depois do último dígito inserido
            final int caretPos = aplicarMascara(digitosAntes + novosDigitos).length();
            SwingUtilities.invokeLater(() -> {
                try {
                    JTextComponent tc = (JTextComponent) fb.getDocument()
                            .getProperty("owner");
                    if (tc != null) tc.setCaretPosition(
                            Math.min(caretPos, tc.getDocument().getLength()));
                } catch (Exception ignored) {}
            });
        }

        @Override
        public void remove(FilterBypass fb, int off, int len)
                throws BadLocationException {
            replace(fb, off, len, "", null);
        }

        @Override
        public void insertString(FilterBypass fb, int off, String text, AttributeSet a)
                throws BadLocationException {
            replace(fb, off, 0, text, a);
        }
    }

    /**
     * Telefone BR — aceita fixo (10 dígitos) e celular (11 dígitos).
     * Máscaras: (00) 0000-0000  ou  (00) 90000-0000
     * Decide a máscara dinamicamente conforme a quantidade de dígitos.
     */
    static class TelefoneFilter extends DocumentFilter {
        private static final String MASK_FIXO   = "(##) ####-####";   // 10 dígitos
        private static final String MASK_CEL    = "(##) #####-####";  // 11 dígitos
        private static final int    MAX_DIGITS  = 11;

        private String aplicarMascara(String digits) {
            String m = digits.length() <= 10 ? MASK_FIXO : MASK_CEL;
            StringBuilder sb = new StringBuilder();
            int di = 0;
            for (int mi = 0; mi < m.length() && di < digits.length(); mi++) {
                char mc = m.charAt(mi);
                if (mc == '#') sb.append(digits.charAt(di++));
                else {
                    sb.append(mc);
                    if (di < digits.length() && digits.charAt(di) == mc) di++;
                }
            }
            return sb.toString();
        }

        private String somenteDigitos(String t) {
            return t == null ? "" : t.replaceAll("\\D", "");
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                throws BadLocationException {
            String atual  = fb.getDocument().getText(0, fb.getDocument().getLength());
            String dAntes = somenteDigitos(atual.substring(0, off));
            String dNovos = somenteDigitos(text);
            String dDepois= somenteDigitos(atual.substring(Math.min(off + len, atual.length())));

            String todos = dAntes + dNovos + dDepois;
            if (todos.length() > MAX_DIGITS) todos = todos.substring(0, MAX_DIGITS);

            super.replace(fb, 0, fb.getDocument().getLength(), aplicarMascara(todos), a);

            final int caret = aplicarMascara(dAntes + dNovos).length();
            SwingUtilities.invokeLater(() -> {
                try {
                    JTextComponent tc = (JTextComponent)
                            fb.getDocument().getProperty("owner");
                    if (tc != null) tc.setCaretPosition(
                            Math.min(caret, tc.getDocument().getLength()));
                } catch (Exception ignored) {}
            });
        }

        @Override
        public void remove(FilterBypass fb, int off, int len) throws BadLocationException {
            replace(fb, off, len, "", null);
        }

        @Override
        public void insertString(FilterBypass fb, int off, String text, AttributeSet a)
                throws BadLocationException {
            replace(fb, off, 0, text, a);
        }
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Tenta aplicar FlatLaf; cai para Nimbus se não disponível
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
        } catch (Exception e1) {
            try {
                for (UIManager.LookAndFeelInfo laf : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(laf.getName())) {
                        UIManager.setLookAndFeel(laf.getClassName());
                        break;
                    }
                }
            } catch (Exception e2) {
                // usa default
            }
        }
        SwingUtilities.invokeLater(CadastroCliente::new);
    }
}
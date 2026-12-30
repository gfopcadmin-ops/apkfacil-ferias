package com.apkfacil.ferias;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkfacil.uikit.Ui;

/**
 * Férias e 13º — calculadora de férias (com abono de 10 dias) e de 13º salário (1ª e 2ª parcelas).
 * APK Fácil, com.apkfacil.ferias. Valores brutos (sem INSS/IRRF).
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF0F766E, C2 = 0xFF06B6D4;
    private static final int DARK = 0xFF0B2430, AMBER = 0xFFFDE68A, GOLD = 0xFFF59E0B;

    private Ui ui;
    private EditText salF, mesF, salD, mesD, tercoAnt;
    private EditText diasGozo;
    private TextView[] abonoChips = new TextView[2];
    private int abono = 0; // 0 nao vende, 1 vende 10 dias
    private LinearLayout outFerias, out13;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APK Fácil · CLT na prática", "Férias e 13º",
                "Calculadora de férias com abono e de 13º salário, sem medo de errar a conta.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        // ===== FÉRIAS =====
        LinearLayout f = ui.card();
        f.addView(ui.tv("Férias", 17, ui.ink, true));
        f.addView(ui.tv("Salário bruto mensal", 13, ui.muted, false), ui.match(10));
        salF = (EditText) ui.input("Ex.: 3.000,00", false);
        f.addView(salF, ui.match(6));
        f.addView(ui.tv("Meses trabalhados no período aquisitivo (1 a 12)", 13, ui.muted, false), ui.match(10));
        mesF = (EditText) ui.input("Ex.: 12", true);
        mesF.setText("12");
        f.addView(mesF, ui.match(6));
        f.addView(ui.tv("Vai vender 10 dias (abono pecuniário)?", 13, ui.muted, false), ui.match(12));
        LinearLayout ar = ui.row();
        String[] opt = {"Não", "Sim, vender 10 dias"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(opt[i], i == 0, C1);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { abono = idx; paintAbono(); } });
            abonoChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            ar.addView(c, lp);
        }
        f.addView(ar);
        body.addView(f);

        TextView bf = ui.button("Calcular férias", C1, C2);
        bf.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calcFerias(); } });
        body.addView(bf);
        outFerias = ui.col();
        body.addView(outFerias);

        // ===== 13º =====
        LinearLayout d = ui.card();
        d.addView(ui.tv("13º salário", 17, ui.ink, true));
        d.addView(ui.tv("Salário bruto mensal", 13, ui.muted, false), ui.match(10));
        salD = (EditText) ui.input("Ex.: 3.000,00", false);
        d.addView(salD, ui.match(6));
        d.addView(ui.tv("Meses trabalhados no ano (1 a 12)", 13, ui.muted, false), ui.match(10));
        mesD = (EditText) ui.input("Ex.: 7", true);
        d.addView(mesD, ui.match(6));
        d.addView(ui.tv("Média de horas extras / adicionais (opcional)", 13, ui.muted, false), ui.match(10));
        tercoAnt = (EditText) ui.input("Ex.: 250,00 — some à base do 13º", false);
        d.addView(tercoAnt, ui.match(6));
        body.addView(d);

        TextView bd = ui.button("Calcular 13º", C1, C2);
        bd.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc13(); } });
        body.addView(bd);
        out13 = ui.col();
        body.addView(out13);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Como funciona", 16, ui.ink, true));
        rules.addView(rule("Férias proporcionais", "Cada mês trabalhado (ou fração de 15 dias ou mais) dá direito a 1/12 do salário. O período aquisitivo vai do aniversário de admissão até a mesma data no ano seguinte."));
        rules.addView(rule("Terço constitucional", "Você recebe 1/3 a mais sobre o valor das férias — inclusive sobre os 10 dias vendidos (abono)."));
        rules.addView(rule("Abono pecuniário", "Você pode vender até 10 dias (1/3 do período). Esses dias são pagos como abono, sem INSS/IRRF, e você trabalha 10 dias em vez de descansar 30."));
        rules.addView(rule("13º: duas parcelas", "1ª parcela = 50% do valor bruto, até 30 de novembro. 2ª parcela até 20 de dezembro, com INSS e IRRF descontados sobre o total."));
        rules.addView(rule("Faltas injustificadas", "Mais de 5 faltas em um ano reduzem os dias de férias (24, 18, 12 ou 6 dias), conforme o art. 130 da CLT."));
        body.addView(rules);

        TextView foot = ui.tv("Feito pela APK Fácil. Valores brutos, estimativa sem descontos legais; confira o holerite e a convenção coletiva.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paintAbono();
    }

    private LinearLayout rule(String t, String d) {
        LinearLayout c = ui.col();
        c.setPadding(0, ui.dp(8), 0, 0);
        c.addView(ui.tv(t, 14.5f, ui.ink, true));
        c.addView(ui.tv(d, 13, ui.muted, false));
        return c;
    }

    private void paintAbono() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == abono;
            abonoChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            abonoChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            abonoChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    private void line(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        TextView a = ui.tv(k, 13.5f, 0xFFB8D4DC, false);
        r.addView(a, ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private LinearLayout panel() {
        LinearLayout p = ui.panel(DARK, 26, 18);
        p.setLayoutParams(ui.match(16));
        return p;
    }

    private void calcFerias() {
        outFerias.removeAllViews();
        double sal = Ui.parse(salF.getText().toString());
        double m = Ui.parse(mesF.getText().toString());
        if (!(sal > 0)) { ui.toast("Informe o salário bruto"); return; }
        int meses = (int) Math.round(m);
        if (meses < 1 || meses > 12) { ui.toast("Meses trabalhados: de 1 a 12"); return; }

        int diasDireito = Math.min(30, meses * 2 + (meses == 1 ? 0 : 0)); // 2,5 dias por mês -> floor
        diasDireito = (int) Math.min(30, Math.floor(meses * 2.5));
        int diasAbono = (abono == 1 && diasDireito >= 25) ? 10 : 0;
        int diasDescanso = diasDireito - diasAbono;

        double salDia = sal / 30.0;
        double valorFerias = salDia * diasDescanso;
        double valorAbono = salDia * diasAbono;
        double tercoFerias = valorFerias / 3.0;
        double tercoAbono = valorAbono / 3.0;
        double total = valorFerias + valorAbono + tercoFerias + tercoAbono;
        double inssBase = valorFerias + tercoFerias; // abono é isento

        LinearLayout p = panel();
        p.addView(ui.tv("FÉRIAS — TOTAL BRUTO", 11.5f, 0xFFB8D4DC, true));
        TextView big = ui.tv(Ui.brl(total), 31, AMBER, true);
        big.setPadding(0, ui.dp(4), 0, ui.dp(2));
        p.addView(big);
        p.addView(ui.tv(diasDireito + " dias de direito · " + diasDescanso + " de descanso" + (diasAbono > 0 ? " + " + diasAbono + " vendidos" : ""), 12.5f, 0xFFB8D4DC, false));
        p.addView(ui.divider());
        line(p, "Férias (" + diasDescanso + " dias × " + Ui.brl(salDia) + ")", Ui.brl(valorFerias), 0xFFFFFFFF, false);
        if (diasAbono > 0) line(p, "Abono pecuniário (" + diasAbono + " dias)", Ui.brl(valorAbono), 0xFFFFFFFF, false);
        line(p, "1/3 constitucional", Ui.brl(tercoFerias + tercoAbono), 0xFFFFFFFF, false);
        line(p, "Base estimada p/ INSS/IRRF (sem abono)", Ui.brl(inssBase), 0xFF9AD4E6, false);
        if (abono == 1 && diasAbono == 0) {
            TextView w = ui.tv("O abono só é permitido quando você tem direito a 25 dias ou mais (período aquisitivo completo o suficiente).", 12.5f, 0xFFFDE68A, false);
            w.setPadding(0, ui.dp(8), 0, 0);
            p.addView(w);
        }
        TextView nt = ui.tv("Proporcional: " + meses + "/12 do período. Se o período integral foi trabalhado, os 30 dias são devidos por inteiro.", 12.5f, 0xFFB8D4DC, false);
        nt.setPadding(0, ui.dp(10), 0, 0);
        p.addView(nt);
        outFerias.addView(p);

        LinearLayout tip = ui.card();
        tip.addView(ui.tv("Exemplo de pagamento", 15, ui.ink, true));
        tip.addView(ui.tv("Férias devem ser pagas até 2 dias antes do início do descanso. O adicional de 1/3 e o abono são pagos junto — e o abono pecuniário não sofre INSS nem IRRF.", 13, ui.muted, false), ui.match(6));
        outFerias.addView(tip);
    }

    private void calc13() {
        out13.removeAllViews();
        double sal = Ui.parse(salD.getText().toString());
        double m = Ui.parse(mesD.getText().toString());
        if (!(sal > 0)) { ui.toast("Informe o salário bruto"); return; }
        int meses = (int) Math.round(m);
        if (meses < 1 || meses > 12) { ui.toast("Meses no ano: de 1 a 12"); return; }
        double extras = Ui.parse(tercoAnt.getText().toString());
        if (!(extras > 0)) extras = 0;

        double base = sal + extras;
        double bruto = base * meses / 12.0;
        double parcela1 = bruto * 0.5;
        double parcela2 = bruto - parcela1; // ainda sem descontos

        LinearLayout p = panel();
        p.addView(ui.tv("13º SALÁRIO — TOTAL BRUTO", 11.5f, 0xFFB8D4DC, true));
        TextView big = ui.tv(Ui.brl(bruto), 31, AMBER, true);
        big.setPadding(0, ui.dp(4), 0, ui.dp(2));
        p.addView(big);
        p.addView(ui.tv(meses + "/12 de " + Ui.brl(base) + (extras > 0 ? " (com adicionais)" : ""), 12.5f, 0xFFB8D4DC, false));
        p.addView(ui.divider());
        line(p, "1ª parcela (50%) — até 30/11", Ui.brl(parcela1), 0xFFFFFFFF, false);
        line(p, "2ª parcela (bruta) — até 20/12", Ui.brl(parcela2), 0xFFFFFFFF, false);
        line(p, "INSS + IRRF", "descontados na 2ª", 0xFF9AD4E6, false);
        TextView nt = ui.tv("A 1ª parcela é paga sem descontos. Na 2ª são descontados INSS e IRRF calculados sobre o 13º bruto total (e a 1ª parcela já paga é abatida).", 12.5f, 0xFFB8D4DC, false);
        nt.setPadding(0, ui.dp(10), 0, 0);
        p.addView(nt);
        out13.addView(p);

        LinearLayout tip = ui.card();
        tip.addView(ui.tv("Quem tem direito", 15, ui.ink, true));
        tip.addView(ui.tv("Todo trabalhador com carteira assinada, doméstico, rural e servidor comissionado. Cada mês com 15 dias ou mais trabalhados conta como mês inteiro. Quem foi demitido sem justa causa recebe o 13º proporcional na rescisão.", 13, ui.muted, false), ui.match(6));
        out13.addView(tip);
    }
}

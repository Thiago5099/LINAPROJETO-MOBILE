package com.example.projeto.Feature.Cardapio;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projeto.R;
import com.example.projeto.Data.BancoHelper;

public class ReceitaActivity extends AppCompatActivity {

    private static final String VAZIO = "—";

    private TextView    textMomento;
    private TextView    textTitulo;
    private TextView    textTempo;
    private TextView    textKcal;
    private LinearLayout layoutTags;       // container das tags de restrição (dinâmico)
    private TextView    textIngredientes;
    private TextView    textPreparo;
    private TextView    textNutricional;
    private ImageView   imageReceita;

    private String nomeDrawableImagem = null;

    /**
     * Preenche extras para {@link ReceitaActivity}.
     */
    public static void putRecipeExtras(Intent it,
                                       @Nullable String momentoUi,
                                       @Nullable Long refeicaoId,
                                       @Nullable String titulo,
                                       @Nullable String tempoFmt,
                                       @Nullable String kcalFmt,
                                       @Nullable String ingredientes,
                                       @Nullable String preparo,
                                       @Nullable String periodoQuery) {

        it.putExtra(ReceitaIntentKeys.MOMENTO, momentoUi);
        it.putExtra(ReceitaIntentKeys.TITULO, titulo);
        it.putExtra(ReceitaIntentKeys.TEMPO, tempoFmt);
        it.putExtra(ReceitaIntentKeys.KCAL, kcalFmt);
        it.putExtra(ReceitaIntentKeys.INGREDIENTES, ingredientes);
        it.putExtra(ReceitaIntentKeys.PREPARO, preparo);

        if (refeicaoId != null && refeicaoId > 0L) {
            it.putExtra(ReceitaIntentKeys.REFEICAO_ID, refeicaoId);
        }
        if (periodoQuery != null && !periodoQuery.trim().isEmpty()) {
            it.putExtra(ReceitaIntentKeys.PERIODO_QUERY, periodoQuery.trim());
        }
    }

    static String vazio(@Nullable String s) {
        return s == null || s.trim().isEmpty() ? VAZIO : s.trim();
    }

    @Override
    protected void onCreate(Bundle b) {
        EdgeToEdge.enable(this);
        super.onCreate(b);
        setContentView(R.layout.activity_cardapio_receita);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnVoltar = findViewById(R.id.buttonVoltarReceita);
        btnVoltar.setOnClickListener(v -> finish());

        textMomento      = findViewById(R.id.textReceitaMomento);
        textTitulo       = findViewById(R.id.textTituloReceita);
        textTempo        = findViewById(R.id.textTagTempo);
        textKcal         = findViewById(R.id.textTagKcal);
        layoutTags       = findViewById(R.id.layoutTags);
        textIngredientes = findViewById(R.id.textIngredientes);
        textPreparo      = findViewById(R.id.textModoDePreparo);
        textNutricional  = findViewById(R.id.textInformacoesNutricionais);
        imageReceita     = findViewById(R.id.imageReceita);

        aplicarCamposLocais(getIntent());

        long refeicaoId  = getIntent().hasExtra(ReceitaIntentKeys.REFEICAO_ID)
                ? getIntent().getLongExtra(ReceitaIntentKeys.REFEICAO_ID, 0L) : 0L;
        String periodo   = getIntent().getStringExtra(ReceitaIntentKeys.PERIODO_QUERY);
        String nomeBusca = getIntent().getStringExtra(ReceitaIntentKeys.TITULO);

        BancoHelper.ReceitaDetalhe detalhe =
                new BancoHelper(this).buscarReceita(refeicaoId, periodo, nomeBusca);
        if (detalhe != null) {
            aplicarDetalheLocal(detalhe);
        }
    }

    private void aplicarCamposLocais(Intent intent) {
        textMomento.setText(vazio(intent.getStringExtra(ReceitaIntentKeys.MOMENTO)));
        textTitulo.setText(vazio(intent.getStringExtra(ReceitaIntentKeys.TITULO)));
        textTempo.setText(vazio(intent.getStringExtra(ReceitaIntentKeys.TEMPO)));
        textKcal.setText(vazio(intent.getStringExtra(ReceitaIntentKeys.KCAL)));
        textIngredientes.setText(vazio(intent.getStringExtra(ReceitaIntentKeys.INGREDIENTES)));
        textPreparo.setText(vazio(intent.getStringExtra(ReceitaIntentKeys.PREPARO)));
        textNutricional.setText(VAZIO);
        // Sem restrições ainda — limpa o container
        layoutTags.removeAllViews();
        if (imageReceita != null) {
            imageReceita.setImageResource(R.drawable.ic_refeicao);
        }
    }

    private void aplicarDetalheLocal(BancoHelper.ReceitaDetalhe detalhe) {
        textMomento.setText(vazio(detalhe.periodo));
        textTitulo.setText(vazio(detalhe.nome));
        textTempo.setText(detalhe.tempo + " min");
        textKcal.setText(detalhe.calorias + " kcal");
        textIngredientes.setText(vazio(detalhe.ingredientes));
        textPreparo.setText(vazio(detalhe.preparo));
        textNutricional.setText(vazio(detalhe.nutricional));

        // Gera as tags de restrição dinamicamente
        aplicarTagsRestricao(detalhe.restricoes);

        nomeDrawableImagem = detalhe.imagem;
        aplicarImagem();
    }

    /**
     * Cria uma tag (CardView + TextView) para cada linha de restrição no banco.
     *
     * Exemplo de valor no banco:  "Sem Glúten\nSem Lactose"
     *   → aparece 2 tags: [Sem Glúten] [Sem Lactose]
     *
     * Exemplo de valor no banco:  "Sem Glúten"
     *   → aparece 1 tag: [Sem Glúten]
     *
     * Se restricoes for nulo/vazio, nenhuma tag é exibida.
     */
    private void aplicarTagsRestricao(@Nullable String restricoes) {
        layoutTags.removeAllViews(); // garante que não acumula entre chamadas

        if (restricoes == null || restricoes.trim().isEmpty()) {
            return;
        }

        String[] itens = restricoes.split("\\n");
        boolean primeiro = true;

        for (String item : itens) {
            String texto = item.trim();
            if (texto.isEmpty()) continue;

            // Margem entre tags (a partir da segunda)
            int marginEndPx = primeiro ? 0
                    : (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 8,
                    getResources().getDisplayMetrics());

            // --- CardView externo (fundo verde arredondado) ---
            CardView card = new CardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            if (!primeiro) {
                cardParams.setMarginStart(
                        (int) TypedValue.applyDimension(
                                TypedValue.COMPLEX_UNIT_DIP, 8,
                                getResources().getDisplayMetrics()));
            }
            card.setLayoutParams(cardParams);
            card.setRadius(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 12,
                    getResources().getDisplayMetrics()));
            card.setCardBackgroundColor(0xFFB8E3D8); // #B8E3D8

            // --- TextView interno (texto da tag) ---
            TextView tv = new TextView(this);
            int paddingPx = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 6,
                    getResources().getDisplayMetrics());
            tv.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
            tv.setText(texto);
            tv.setTextColor(0xFF000000);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);

            card.addView(tv);
            layoutTags.addView(card);
            primeiro = false;
        }
    }

    /**
     * Carrega a imagem da receita a partir do nome do drawable salvo no banco.
     * Exemplo: "ic_receitas_refeicao_cafe_1" → R.drawable.ic_receitas_refeicao_cafe_1
     * Fallback para ic_refeicao se o drawable não for encontrado.
     */
    private void aplicarImagem() {
        if (imageReceita == null) return;

        if (nomeDrawableImagem == null || nomeDrawableImagem.trim().isEmpty()) {
            imageReceita.setImageResource(R.drawable.ic_refeicao);
            return;
        }

        int resId = getResources().getIdentifier(
                nomeDrawableImagem.trim(),
                "drawable",
                getPackageName());

        imageReceita.setImageResource(resId != 0 ? resId : R.drawable.ic_refeicao);
    }
}
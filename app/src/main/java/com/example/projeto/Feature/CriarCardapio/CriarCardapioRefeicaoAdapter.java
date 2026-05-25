package com.example.projeto.Feature.CriarCardapio;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.projeto.R;
import com.example.projeto.Feature.Cardapio.ReceitaActivity;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CriarCardapioRefeicaoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_ITEM = 1;

    private List<Object> listaComHeaders; // Pode conter String (header) ou CriarCardapioRefeicao (item)
    private List<CriarCardapioRefeicao> listaOriginal;
    private Set<Integer> selecionados;
    /** Um índice selecionado por período (café, almoço, lanche da tarde, jantar) — no máximo 4. */

    public interface OnSelecaoChange {
        void onChange(int total);
    }

    private OnSelecaoChange listener;

    public CriarCardapioRefeicaoAdapter(List<CriarCardapioRefeicao> lista, Set<Integer> selecionados, OnSelecaoChange listener) {
        this.listaOriginal = lista;
        this.selecionados = selecionados;
        this.listener = listener;
        this.listaComHeaders = criarListaComHeaders(lista);
    }

    private List<Object> criarListaComHeaders(List<CriarCardapioRefeicao> lista) {
        List<Object> resultado = new ArrayList<>();
        Map<String, List<CriarCardapioRefeicao>> agrupado = new LinkedHashMap<>();
        
        // Agrupar por tipo
        for (CriarCardapioRefeicao r : lista) {
            agrupado.computeIfAbsent(r.tipo, k -> new ArrayList<>()).add(r);
        }
        
        // Adicionar headers e itens
        for (Map.Entry<String, List<CriarCardapioRefeicao>> entry : agrupado.entrySet()) {
            resultado.add(entry.getKey()); // Header
            resultado.addAll(entry.getValue()); // Itens do período
        }
        
        return resultado;
    }

    @Override
    public int getItemViewType(int position) {
        return listaComHeaders.get(position) instanceof String ? VIEW_TYPE_HEADER : VIEW_TYPE_ITEM;
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView txtHeader;

        public HeaderViewHolder(View itemView) {
            super(itemView);
            txtHeader = itemView.findViewById(R.id.txtHeaderPeriodo);
        }
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tipo, titulo, info;
        Button botao;
        MaterialCardView card;

        public ItemViewHolder(View itemView) {
            super(itemView);
            tipo = itemView.findViewById(R.id.txtTipo);
            titulo = itemView.findViewById(R.id.txtTitulo);
            info = itemView.findViewById(R.id.txtInfo);
            botao = itemView.findViewById(R.id.btnReceita);
            card = itemView.findViewById(R.id.cardItem);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_header_periodo, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_criar_cardapio_refeicao, parent, false);
            return new ItemViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String periodo = (String) listaComHeaders.get(position);
            ((HeaderViewHolder) holder).txtHeader.setText(periodo);
        } else {
            ItemViewHolder itemHolder = (ItemViewHolder) holder;
            CriarCardapioRefeicao r = (CriarCardapioRefeicao) listaComHeaders.get(position);
            
            // Encontrar posição original
            int posicaoOriginal = listaOriginal.indexOf(r);

            // 🔥 SETANDO DADOS
            itemHolder.tipo.setText(r.tipo);
            itemHolder.titulo.setText(r.nome);
            itemHolder.info.setText("⏱\uFE0F"+ r.tempo + " • " +"⚡"+ r.kcal);

            // 🔥 COR DE SELEÇÃO
            if (selecionados.contains(posicaoOriginal)) {
                itemHolder.card.setCardBackgroundColor(Color.parseColor("#C8E6C9")); // verde claro
            } else {
                itemHolder.card.setCardBackgroundColor(Color.WHITE);
            }

            // Um período = um tipo (Café da manhã, Almoço, Lanche da tarde, Jantar).
            // Ao escolher outra opção do mesmo período, a anterior é desmarcada.
            itemHolder.card.setOnClickListener(v -> {
                if (selecionados.contains(posicaoOriginal)) {
                    selecionados.remove(posicaoOriginal);
                    notifyItemChanged(position);
                } else {
                    String tipoSel = r.tipo;
                    List<Integer> desmarcar = new ArrayList<>();
                    Iterator<Integer> it = selecionados.iterator();
                    while (it.hasNext()) {
                        int idx = it.next();
                        if (mesmoPeriodo(tipoSel, listaOriginal.get(idx).tipo)) {
                            it.remove();
                            desmarcar.add(idx);
                        }
                    }
                    selecionados.add(posicaoOriginal);
                    
                    // Atualizar todos os itens afetados
                    listaComHeaders = criarListaComHeaders(listaOriginal);
                    notifyDataSetChanged();
                }

                if (listener != null) {
                    listener.onChange(selecionados.size());
                }
            });

            // 🔥 BOTÃO RECEITA (pode evoluir depois)
            itemHolder.botao.setOnClickListener(v -> {
                Context ctx = itemHolder.itemView.getContext();
                Intent it = new Intent(ctx, ReceitaActivity.class);
                String ing = r.ingredientesTexto != null ? r.ingredientesTexto : null;
                String prep = r.preparoTexto != null ? r.preparoTexto : null;
                Long refId = r.refeicaoId != null && r.refeicaoId > 0L ? r.refeicaoId : null;

                ReceitaActivity.putRecipeExtras(it,
                        r.tipo,
                        refId,
                        r.nome,
                        r.tempo,
                        r.kcal,
                        ing,
                        prep,
                        r.tipo);
                ctx.startActivity(it);
            });
        }
    }

    @Override
    public int getItemCount() {
        return listaComHeaders.size();
    }

    private static boolean mesmoPeriodo(String tipoA, String tipoB) {
        if (tipoA == null || tipoB == null) return false;
        return tipoA.equals(tipoB);
    }
}

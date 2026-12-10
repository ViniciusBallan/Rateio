package edu.utfpr.rateio.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import edu.utfpr.rateio.R
import edu.utfpr.rateio.entity.Rateio

// monta as linhas do resultado (nome + valor)
// BaseAdapter obriga essas 4 funcoes
class RateioAdapter(val context: Context, val registros: MutableList<Rateio>) : BaseAdapter() {

    override fun getCount(): Int {
        return registros.size
    }

    override fun getItem(pos: Int): Any? {
        return registros.get(pos)
    }

    // Rateio nao tem id, devolve a posicao
    override fun getItemId(pos: Int): Long {
        return pos.toLong()
    }

    override fun getView(pos: Int, p1: View?, p2: ViewGroup?): View? {

        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val elementoLista = inflater.inflate(R.layout.elemento_lista, null)

        val tvNome = elementoLista.findViewById<TextView>(R.id.tvNomeElementoLista)
        val tvValor = elementoLista.findViewById<TextView>(R.id.tvValorElementoLista)

        val rateio = registros.get(pos)

        tvNome.text = rateio.nome
        tvValor.text = String.format("R$ %.2f", rateio.valor) // %.2f = 2 casas

        return elementoLista
    }
}

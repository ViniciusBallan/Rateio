package edu.utfpr.rateio.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.TextView
import edu.utfpr.rateio.EditarPessoaActivity
import edu.utfpr.rateio.R
import edu.utfpr.rateio.entity.Pessoa

// monta cada linha da lista de pessoas (igual MeuAdapter do prof)
class PessoaAdapter(val context: Context, val registros: MutableList<Pessoa>) : BaseAdapter() {

    // quantas linhas (se der 0 nao aparece nada)
    override fun getCount(): Int {
        return registros.size
    }

    override fun getItem(pos: Int): Any? {
        return registros.get(pos)
    }

    // aqui tem id de verdade (_id do banco)
    override fun getItemId(pos: Int): Long {
        return registros.get(pos).id.toLong()
    }

    // roda uma vez pra cada linha
    override fun getView(pos: Int, p1: View?, p2: ViewGroup?): View? {

        // transforma o xml da linha em tela
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val elementoLista = inflater.inflate(R.layout.elemento_pessoa, null)

        val tvNome = elementoLista.findViewById<TextView>(R.id.tvNomeElementoPessoa)
        val btEditar = elementoLista.findViewById<ImageButton>(R.id.btEditarElementoPessoa)

        val pessoa = registros.get(pos)

        tvNome.text = pessoa.nome
        // clique de cada linha -> abre edicao levando id e nome
        btEditar.setOnClickListener {
            val intent = Intent(context, EditarPessoaActivity::class.java)
            intent.putExtra("id", pessoa.id) // chave "id", la le com getIntExtra("id", 0)
            intent.putExtra("nome", pessoa.nome)
            context.startActivity(intent) // adapter nao e activity, usa o context
        }

        return elementoLista
    }
}

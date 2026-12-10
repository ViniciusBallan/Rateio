package edu.utfpr.rateio

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.utfpr.rateio.database.DatabaseHandler
import edu.utfpr.rateio.databinding.ActivityLancarDespesaBinding
import edu.utfpr.rateio.entity.Despesa

// tela de lancar despesa (valor, checkbox compartilhada, spinner quem paga)
class LancarDespesaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLancarDespesaBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLancarDespesaBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this) // criar antes de usar o banco (carregarSpinner usa)

        carregarSpinner()

        // roda toda vez que marca/desmarca. marcou = desabilita o spinner
        binding.cbCompartilhada.setOnCheckedChangeListener { _, marcado ->
            binding.spQuemPaga.isEnabled = !marcado
        }

        binding.btAdicionar.setOnClickListener {
            btAdicionarOnClick()
        }

        binding.btVoltar.setOnClickListener {
            finish() // fecha e volta pro menu (sem setResult = CANCELED)
        }

    }

    // preenche o spinner com quem ta no rateio
    private fun carregarSpinner() {
        val nomes = banco.listarPessoasParaRatear().map { it.nome } // lista de Pessoa -> lista de nomes

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item, // layout pronto do android (item fechado)
            nomes
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) // lista aberta

        binding.spQuemPaga.adapter = adapter
    }

    private fun btAdicionarOnClick() {
        val valorTexto = binding.etValor.text.toString()

        // vazio quebra o toDouble()
        if (valorTexto.isEmpty()) {
            Toast.makeText(this, "Informe o valor!", Toast.LENGTH_SHORT).show()
            return
        }
        val compartilhada = binding.cbCompartilhada.isChecked

        // compartilhada nao tem dono, fica ""
        var quemPaga = ""
        if (!compartilhada) {
            // null = spinner vazio (ninguem cadastrado)
            if (binding.spQuemPaga.selectedItem == null) {
                Toast.makeText(this, "Cadastre as pessoas primeiro!", Toast.LENGTH_SHORT).show()
                return
            }
            quemPaga = binding.spQuemPaga.selectedItem.toString()
        }
        val despesa = Despesa(0, valorTexto.toDouble(), compartilhada, quemPaga) // id 0, o banco gera
        banco.inserirDespesa(despesa)

        Toast.makeText(this, "Despesa adicionada!", Toast.LENGTH_SHORT).show()

        // devolve o valor pro menu (registerForActivityResult la na MainActivity)
        val retorno = Intent() // intent vazio, so pra carregar o dado de volta
        retorno.putExtra("valor", despesa.valor)
        setResult(RESULT_OK, retorno)
        finish() // so entrega o resultado quando fecha
    }
}

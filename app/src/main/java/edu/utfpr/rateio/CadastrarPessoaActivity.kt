package edu.utfpr.rateio

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.utfpr.rateio.database.DatabaseHandler
import edu.utfpr.rateio.databinding.ActivityCadastrarPessoaBinding
import edu.utfpr.rateio.entity.Pessoa

// cadastro com AutoCompleteTextView (sugere nomes ja cadastrados)
class CadastrarPessoaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastrarPessoaBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCadastrarPessoaBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root) // aqui tava R.layout e nada funcionava
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this) // antes do carregarSugestoes

        carregarSugestoes()

        binding.btCadastrar.setOnClickListener {
            btCadastrarOnClick()
        }

        binding.btVoltar.setOnClickListener {
            finish()
        }
    }

    // chama ao abrir e depois de cada cadastro (pra sugestao ja ter o nome novo)
    private fun carregarSugestoes() {
        val pessoas = banco.listarTodasPessoas()
        val nomes = pessoas.map { it.nome } // so os nomes, o autocomplete mostra texto

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line, // android.R = layout pronto
            nomes
        )
        binding.actvNome.setAdapter(adapter) // ele filtra sozinho enquanto digita
    }

    private fun btCadastrarOnClick() {
        val nome = binding.actvNome.text.toString().trim() // trim tira espaco do comeco/fim

        if (nome.isEmpty()) {
            Toast.makeText(this, "Informe o nome!", Toast.LENGTH_SHORT).show()
            return
        }

        banco.inserirPessoa(Pessoa(0, nome)) // grava nas 2 tabelas

        Toast.makeText(this, "Cadastrado!", Toast.LENGTH_SHORT).show()
        binding.actvNome.setText("")
        carregarSugestoes()
        // sem finish: cadastra varias pessoas seguidas
    }
}

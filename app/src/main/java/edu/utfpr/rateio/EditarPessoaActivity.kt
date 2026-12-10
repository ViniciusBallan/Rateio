package edu.utfpr.rateio

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.utfpr.rateio.database.DatabaseHandler
import edu.utfpr.rateio.databinding.ActivityEditarPessoaBinding
import edu.utfpr.rateio.entity.Pessoa

// tela de cadastro/edicao (salvar, excluir, pesquisar) - igual a MainActivity do exemplo do prof
class EditarPessoaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarPessoaBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditarPessoaBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)

        setButtonListeners()

        // recebe o que veio do putExtra (PessoaAdapter, botao do lapis)
        // 0 = valor padrao quando nao veio nada (abriu pelo Nova Pessoa)
        if (intent.getIntExtra("id", 0) != 0) {
            // veio do lapis -> preenche, salvar vai alterar
            binding.etCod.setText(intent.getIntExtra("id", 0).toString())
            binding.etNome.setText(intent.getStringExtra("nome"))
        } else {
            // pessoa nova -> esconde o que nao precisa
            // GONE some e nao ocupa espaco (INVISIBLE deixa o buraco)
            binding.btExcluir.visibility = View.GONE
            binding.btPesquisar.visibility = View.GONE
            binding.tvCod.visibility = View.GONE
            binding.etCod.visibility = View.GONE
        }
    }

    private fun setButtonListeners() {
        binding.btSalvar.setOnClickListener { btSalvarOnClick() }
        binding.btExcluir.setOnClickListener { btExcluirOnClick() }
        binding.btPesquisar.setOnClickListener { btPesquisarOnClick() }
        binding.btVoltar.setOnClickListener { finish() }
    }



    private fun btSalvarOnClick() {
        val nome = binding.etNome.text.toString().trim()

        if (nome.isEmpty()) {
            Toast.makeText(this, "Informe o nome!", Toast.LENGTH_SHORT).show()
            return
        }

        // cod vazio = novo (insert) / cod preenchido = ja existe (update)
        if (binding.etCod.text.toString().isEmpty()) {
            banco.inserirPessoa(Pessoa(0, nome))
        } else {
            val cod = binding.etCod.text.toString().toInt()
            // update com nome repetido (UNIQUE) lanca excecao, o insert nao
            try {
                banco.alterarPessoa(Pessoa(cod, nome))
            } catch (e: Exception) {
                Toast.makeText(this, "Já existe uma pessoa com esse nome!", Toast.LENGTH_SHORT).show()
                return
            }
        }

        Toast.makeText(this, "Sucesso!", Toast.LENGTH_SHORT).show()
        finish() // volta pra lista, o onStart de la recarrega
    }

    private fun btExcluirOnClick() {
        // "".toInt() quebra o app
        if (binding.etCod.text.toString().isEmpty()) {
            Toast.makeText(this, "Informe o código!", Toast.LENGTH_SHORT).show()
            return
        }

        val cod = binding.etCod.text.toString().toInt()
        banco.excluirPessoa(cod) // pra excluir so precisa do id

        Toast.makeText(this, "Excluído!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun btPesquisarOnClick() {
        if (binding.etCod.text.toString().isEmpty()) {
            Toast.makeText(this, "Informe o código!", Toast.LENGTH_SHORT).show()
            return
        }

        val cod = binding.etCod.text.toString().toInt()
        val pessoa = banco.pesquisarPessoa(cod) // volta Pessoa? (pode ser null)

        if (pessoa != null) {
            binding.etNome.setText(pessoa.nome)
        } else {
            Toast.makeText(this, "Registro não encontrado!", Toast.LENGTH_SHORT).show()
        }
    }
}

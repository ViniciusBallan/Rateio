package edu.utfpr.rateio.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import edu.utfpr.rateio.entity.Despesa
import edu.utfpr.rateio.entity.Pessoa

// todo o SQL fica aqui
// (context, nome do arquivo, null, versao) -> mudou tabela? sobe a versao ou desinstala o app
class DatabaseHandler(context: Context) : SQLiteOpenHelper(context, "rateio.db", null, 1) {

    // so roda 1 vez, quando o banco ainda nao existe
    override fun onCreate(banco: SQLiteDatabase?) {
        // historico de todo mundo (usa na sugestao do autocomplete)
        banco?.execSQL(
            "CREATE TABLE IF NOT EXISTS todasAsPessoas " +
                    "(_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome TEXT UNIQUE)"
        )
        // so quem ta nessa refeicao (entra na divisao)
        banco?.execSQL(
            "CREATE TABLE IF NOT EXISTS pessoaParaRatear " +
                    "(_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome TEXT UNIQUE)"
        )
        // REAL = decimal / compartilhada INTEGER = 1 ou 0
        banco?.execSQL(
            "CREATE TABLE IF NOT EXISTS despesas " +
                    "(_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "valor REAL, " +
                    "compartilhada INTEGER, " +
                    "quemPaga TEXT)"
        )
    }

    // roda quando aumenta a versao: apaga tudo e cria de novo
    override fun onUpgrade(banco: SQLiteDatabase?, p1: Int, p2: Int) {
        banco?.execSQL("DROP TABLE IF EXISTS todasAsPessoas")
        banco?.execSQL("DROP TABLE IF EXISTS pessoaParaRatear")
        banco?.execSQL("DROP TABLE IF EXISTS despesas")
        onCreate(banco)
    }

    // INSERT nas 2 tabelas
    // nome repetido (UNIQUE): o insert so nao grava, nao quebra
    fun inserirPessoa(pessoa: Pessoa) {
        val banco = this.writableDatabase

        val registro = ContentValues() // coluna -> valor (sem _id, o autoincrement gera)
        registro.put("nome", pessoa.nome)

        banco.insert("todasAsPessoas", null, registro)
        banco.insert("pessoaParaRatear", null, registro)
    }

    // SELECT * FROM todasAsPessoas
    fun listarTodasPessoas(): MutableList<Pessoa> {
        val banco = this.writableDatabase

        // tabela, colunas, where, args do where, group by, having, order by
        val registros: Cursor = banco.query(
            "todasAsPessoas",
            null,
            null,
            null,
            null,
            null,
            null
        )

        val saida = mutableListOf<Pessoa>()

        // cursor anda linha por linha, false quando acaba
        while (registros.moveToNext()) {
            val pessoa = Pessoa(
                registros.getInt(ID), // le pela posicao da coluna
                registros.getString(NOME)
            )
            saida.add(pessoa)
        }

        return saida
    }

    // igual o de cima, muda so a tabela (usa no spinner, no rateio e na lista)
    fun listarPessoasParaRatear(): MutableList<Pessoa> {
        val banco = this.writableDatabase

        val registros: Cursor = banco.query(
            "pessoaParaRatear",
            null,
            null,
            null,
            null,
            null,
            null
        )

        val saida = mutableListOf<Pessoa>()

        while (registros.moveToNext()) {
            val pessoa = Pessoa(
                registros.getInt(ID),
                registros.getString(NOME)
            )
            saida.add(pessoa)
        }

        return saida
    }

    fun inserirDespesa(despesa: Despesa) {
        val banco = this.writableDatabase

        val registro = ContentValues()
        registro.put("valor", despesa.valor)
        registro.put("compartilhada", if (despesa.compartilhada) 1 else 0) // boolean -> 1/0
        registro.put("quemPaga", despesa.quemPaga)

        banco.insert("despesas", null, registro)
    }

    fun listarDespesas(): MutableList<Despesa> {
        val banco = this.writableDatabase

        val registros: Cursor = banco.query(
            "despesas",
            null,
            null,
            null,
            null,
            null,
            null
        )

        val saida = mutableListOf<Despesa>()

        while (registros.moveToNext()) {
            val despesa = Despesa(
                registros.getInt(ID),
                registros.getDouble(VALOR),
                registros.getInt(COMPARTILHADA) == 1, // 1/0 -> boolean de volta
                registros.getString(QUEM_PAGA)
            )
            saida.add(despesa)
        }

        return saida
    }

    // UPDATE pessoaParaRatear SET nome = ... WHERE _id = ...
    fun alterarPessoa(pessoa: Pessoa) {
        val banco = this.writableDatabase

        // pega o nome antigo ANTES do update (pra arrumar as despesas)
        val antiga = pesquisarPessoa(pessoa.id)
        val registro = ContentValues()
        registro.put("nome", pessoa.nome)

        // tabela, SET, WHERE, args -> sem where altera TODAS as linhas
        banco.update(
            "pessoaParaRatear",
            registro,
            "_id = ${pessoa.id}",
            null
        )
        // despesa guarda o nome, entao troca o quemPaga tambem senao perde a despesa no rateio
        if (antiga != null) {
            val registroDespesa = ContentValues()
            registroDespesa.put("quemPaga", pessoa.nome)

            // ? = o android coloca o valor do array (texto precisa de aspas, ele cuida disso)
            banco.update(
                "despesas",
                registroDespesa,
                "quemPaga = ?",
                arrayOf(antiga.nome)
            )
        }
    }

    // DELETE FROM pessoaParaRatear WHERE _id = ...
    // continua em todasAsPessoas (segue aparecendo na sugestao)
    fun excluirPessoa(id: Int) {
        val banco = this.writableDatabase

        banco.delete(
            "pessoaParaRatear",
            "_id = $id",
            null
        )
    }

    // SELECT com WHERE, traz 1 ou nenhum -> Pessoa? (pode voltar null)
    fun pesquisarPessoa(id: Int): Pessoa? {
        val banco = this.writableDatabase

        val registros: Cursor = banco.query(
            "pessoaParaRatear",
            null,
            "_id = $id", // 3o parametro = where
            null,
            null,
            null,
            null
        )

        // if e nao while: id e unico, no maximo 1 linha
        if (registros.moveToNext()) {
            return Pessoa(id, registros.getString(NOME))
        } else {
            return null
        }
    }

    // posicao das colunas (ordem do CREATE TABLE)
    companion object {
        private const val ID = 0
        private const val NOME = 1 // tabelas de pessoa
        private const val VALOR = 1 // tabela despesas
        private const val COMPARTILHADA = 2
        private const val QUEM_PAGA = 3
    }
}

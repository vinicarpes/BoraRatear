package br.edu.utfpr.model.boraratear

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.edu.utfpr.boraratear.model.Despesa

class BancoDadosHelper(context: Context) :
    SQLiteOpenHelper(context, "Boraratear.db", null, 2) {

    companion object {
        const val TABELA_TODAS = "todasAsPessoas"
        const val TABELA_RATEIO = "pessoaParaRatear"
        const val TABELA_DESPESAS = "Despesas"

        const val COLUNA_ID = "id"
        const val COLUNA_NOME = "nome"
    }

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE $TABELA_TODAS (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL COLLATE NOCASE UNIQUE
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABELA_RATEIO (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL COLLATE NOCASE UNIQUE
            )
        """)

        criarTabelaDespesas(db)
    }

    private fun criarTabelaDespesas(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABELA_DESPESAS (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                valor REAL NOT NULL,
                compartilhada INTEGER NOT NULL,
                pessoaPagadora TEXT
            )
        """)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            criarTabelaDespesas(db)
        }
    }

    fun buscarPessoas(nome: String): List<String> {

        val lista = mutableListOf<String>()

        val cursor = readableDatabase.rawQuery(
            """
            SELECT $COLUNA_NOME
            FROM $TABELA_TODAS
            WHERE $COLUNA_NOME LIKE ?
            ORDER BY $COLUNA_NOME
            """.trimIndent(),
            arrayOf("$nome%")
        )

        while (cursor.moveToNext()) {
            lista.add(cursor.getString(0))
        }

        cursor.close()

        return lista
    }

    fun cadastrarPessoa(nome: String): Boolean {

        val db = writableDatabase

        val valores = ContentValues().apply {
            put(COLUNA_NOME, nome)
        }

        db.beginTransaction()

        try {
            db.insertWithOnConflict(
                TABELA_TODAS,
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
            )

            val resultado = db.insertWithOnConflict(
                TABELA_RATEIO,
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
            )

            db.setTransactionSuccessful()

            return resultado != -1L

        } finally {
            db.endTransaction()
        }
    }

    fun buscarPessoasParaRatear(): List<String> {

        val lista = mutableListOf<String>()

        val cursor = readableDatabase.rawQuery(
            """
            SELECT $COLUNA_NOME
            FROM $TABELA_RATEIO
            ORDER BY $COLUNA_NOME
            """.trimIndent(),
            null
        )

        while (cursor.moveToNext()) {
            lista.add(cursor.getString(0))
        }

        cursor.close()

        return lista
    }

    fun adicionarDespesa(
        valor: Double,
        compartilhada: Boolean,
        pessoaPagadora: String?
    ): Boolean {

        val valores = ContentValues().apply {
            put("valor", valor)
            put("compartilhada", if (compartilhada) 1 else 0)

            if (compartilhada) {
                putNull("pessoaPagadora")
            } else {
                put("pessoaPagadora", pessoaPagadora)
            }
        }

        val resultado = writableDatabase.insert(
            TABELA_DESPESAS,
            null,
            valores
        )

        return resultado != -1L
    }

    // Recupera todas as despesas cadastradas
    fun buscarDespesas(): List<Despesa> {

        val lista = mutableListOf<Despesa>()

        val cursor = readableDatabase.rawQuery(
            """
        SELECT valor, compartilhada, pessoaPagadora
        FROM $TABELA_DESPESAS
        """.trimIndent(),
            null
        )

        while (cursor.moveToNext()) {

            val valor = cursor.getDouble(0)
            val compartilhada = cursor.getInt(1) == 1

            val pessoaPagadora = if (cursor.isNull(2)) {
                null
            } else {
                cursor.getString(2)
            }

            lista.add(
                Despesa(
                    valor = valor,
                    compartilhada = compartilhada,
                    pessoaPagadora = pessoaPagadora
                )
            )
        }

        cursor.close()

        return lista
    }
}
package br.edu.utfpr.boraratear.model

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BancoDadosHelper(context: Context) :
    SQLiteOpenHelper(context, "Boraratear.db", null, 1) {

    companion object {
        const val TABELA_TODAS = "todasAsPessoas"
        const val TABELA_RATEIO = "pessoaParaRatear"
        const val COLUNA_ID = "id"
        const val COLUNA_NOME = "nome"
    }

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE $TABELA_TODAS (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL COLLATE NOCASE UNIQUE
            )
        """
        )

        db.execSQL(
            """
            CREATE TABLE $TABELA_RATEIO (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL COLLATE NOCASE UNIQUE
            )
        """
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Atualizações futuras do banco de dados.
    }

    fun buscarPessoas(nome: String): List<String> {

        val lista = mutableListOf<String>()

        val db = readableDatabase

        val cursor = db.rawQuery(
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
}
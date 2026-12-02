package com.example.achadosperdidosucsal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "achados.db";
    private static final int DB_VERSION = 1;
    public static final String TABLE = "itens";

    public DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome TEXT NOT NULL, descricao TEXT, local TEXT, data TEXT, status TEXT NOT NULL, " +
                "tipo_midia TEXT, caminho_midia TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long inserir(ItemAchado item) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = valores(item);
        return db.insert(TABLE, null, v);
    }

    public int atualizar(long id, ItemAchado item) {
        return getWritableDatabase().update(TABLE, valores(item), "id = ?", new String[]{String.valueOf(id)});
    }

    public int excluir(long id) {
        return getWritableDatabase().delete(TABLE, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<ItemAchado> listarTodos() {
        return consultar(null, null);
    }

    public List<ItemAchado> buscarPorNome(String nome) {
        return consultar("nome LIKE ?", new String[]{"%" + nome + "%"});
    }

    private ContentValues valores(ItemAchado i) {
        ContentValues v = new ContentValues();
        v.put("nome", i.getNome());
        v.put("descricao", i.getDescricao());
        v.put("local", i.getLocal());
        v.put("data", i.getData());
        v.put("status", i.getStatus());
        v.put("tipo_midia", i.getTipoMidia());
        v.put("caminho_midia", i.getCaminhoMidia());
        return v;
    }

    private List<ItemAchado> consultar(String selection, String[] args) {
        List<ItemAchado> lista = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE, null, selection, args, null, null, "id DESC");
        try {
            while (c.moveToNext()) {
                lista.add(new ItemAchado(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("nome")),
                        c.getString(c.getColumnIndexOrThrow("descricao")),
                        c.getString(c.getColumnIndexOrThrow("local")),
                        c.getString(c.getColumnIndexOrThrow("data")),
                        c.getString(c.getColumnIndexOrThrow("status")),
                        c.getString(c.getColumnIndexOrThrow("tipo_midia")),
                        c.getString(c.getColumnIndexOrThrow("caminho_midia"))
                ));
            }
        } finally { c.close(); }
        return lista;
    }
}

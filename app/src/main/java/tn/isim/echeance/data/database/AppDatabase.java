package tn.isim.echeance.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import tn.isim.echeance.data.dao.DevoirDao;
import tn.isim.echeance.data.dao.MatiereDao;
import tn.isim.echeance.data.entity.Devoir;
import tn.isim.echeance.data.entity.Matiere;

/** Base Room unique (singleton) de l'application. */
@Database(entities = {Matiere.class, Devoir.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract MatiereDao matiereDao();

    public abstract DevoirDao devoirDao();

    private static volatile AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "echeance.db").build();
                }
            }
        }
        return instance;
    }
}

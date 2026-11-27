package com.tokobangunan.buildcraft.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ProjectDao_Impl implements ProjectDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProjectEntity> __insertionAdapterOfProjectEntity;

  private final EntityDeletionOrUpdateAdapter<ProjectEntity> __deletionAdapterOfProjectEntity;

  private final EntityDeletionOrUpdateAdapter<ProjectEntity> __updateAdapterOfProjectEntity;

  public ProjectDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProjectEntity = new EntityInsertionAdapter<ProjectEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `projects` (`id`,`projectName`,`roomName`,`roomType`,`lengthM`,`widthM`,`heightM`,`productId`,`productName`,`productCategory`,`surfaceType`,`colorHex`,`grossAreaM2`,`unitsRequired`,`unitPrice`,`estimatedTotalCost`,`notes`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProjectEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getProjectName());
        statement.bindString(3, entity.getRoomName());
        statement.bindString(4, entity.getRoomType());
        statement.bindDouble(5, entity.getLengthM());
        statement.bindDouble(6, entity.getWidthM());
        statement.bindDouble(7, entity.getHeightM());
        statement.bindString(8, entity.getProductId());
        statement.bindString(9, entity.getProductName());
        statement.bindString(10, entity.getProductCategory());
        statement.bindString(11, entity.getSurfaceType());
        statement.bindString(12, entity.getColorHex());
        statement.bindDouble(13, entity.getGrossAreaM2());
        statement.bindLong(14, entity.getUnitsRequired());
        statement.bindDouble(15, entity.getUnitPrice());
        statement.bindDouble(16, entity.getEstimatedTotalCost());
        statement.bindString(17, entity.getNotes());
        statement.bindLong(18, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfProjectEntity = new EntityDeletionOrUpdateAdapter<ProjectEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `projects` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProjectEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfProjectEntity = new EntityDeletionOrUpdateAdapter<ProjectEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `projects` SET `id` = ?,`projectName` = ?,`roomName` = ?,`roomType` = ?,`lengthM` = ?,`widthM` = ?,`heightM` = ?,`productId` = ?,`productName` = ?,`productCategory` = ?,`surfaceType` = ?,`colorHex` = ?,`grossAreaM2` = ?,`unitsRequired` = ?,`unitPrice` = ?,`estimatedTotalCost` = ?,`notes` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProjectEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getProjectName());
        statement.bindString(3, entity.getRoomName());
        statement.bindString(4, entity.getRoomType());
        statement.bindDouble(5, entity.getLengthM());
        statement.bindDouble(6, entity.getWidthM());
        statement.bindDouble(7, entity.getHeightM());
        statement.bindString(8, entity.getProductId());
        statement.bindString(9, entity.getProductName());
        statement.bindString(10, entity.getProductCategory());
        statement.bindString(11, entity.getSurfaceType());
        statement.bindString(12, entity.getColorHex());
        statement.bindDouble(13, entity.getGrossAreaM2());
        statement.bindLong(14, entity.getUnitsRequired());
        statement.bindDouble(15, entity.getUnitPrice());
        statement.bindDouble(16, entity.getEstimatedTotalCost());
        statement.bindString(17, entity.getNotes());
        statement.bindLong(18, entity.getCreatedAt());
        statement.bindLong(19, entity.getId());
      }
    };
  }

  @Override
  public Object insertProject(final ProjectEntity project,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProjectEntity.insertAndReturnId(project);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteProject(final ProjectEntity project,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfProjectEntity.handle(project);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateProject(final ProjectEntity project,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProjectEntity.handle(project);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ProjectEntity>> getAllProjects() {
    final String _sql = "SELECT * FROM projects ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"projects"}, new Callable<List<ProjectEntity>>() {
      @Override
      @NonNull
      public List<ProjectEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectName = CursorUtil.getColumnIndexOrThrow(_cursor, "projectName");
          final int _cursorIndexOfRoomName = CursorUtil.getColumnIndexOrThrow(_cursor, "roomName");
          final int _cursorIndexOfRoomType = CursorUtil.getColumnIndexOrThrow(_cursor, "roomType");
          final int _cursorIndexOfLengthM = CursorUtil.getColumnIndexOrThrow(_cursor, "lengthM");
          final int _cursorIndexOfWidthM = CursorUtil.getColumnIndexOrThrow(_cursor, "widthM");
          final int _cursorIndexOfHeightM = CursorUtil.getColumnIndexOrThrow(_cursor, "heightM");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "productName");
          final int _cursorIndexOfProductCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "productCategory");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfGrossAreaM2 = CursorUtil.getColumnIndexOrThrow(_cursor, "grossAreaM2");
          final int _cursorIndexOfUnitsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "unitsRequired");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfEstimatedTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTotalCost");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ProjectEntity> _result = new ArrayList<ProjectEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProjectEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpProjectName;
            _tmpProjectName = _cursor.getString(_cursorIndexOfProjectName);
            final String _tmpRoomName;
            _tmpRoomName = _cursor.getString(_cursorIndexOfRoomName);
            final String _tmpRoomType;
            _tmpRoomType = _cursor.getString(_cursorIndexOfRoomType);
            final double _tmpLengthM;
            _tmpLengthM = _cursor.getDouble(_cursorIndexOfLengthM);
            final double _tmpWidthM;
            _tmpWidthM = _cursor.getDouble(_cursorIndexOfWidthM);
            final double _tmpHeightM;
            _tmpHeightM = _cursor.getDouble(_cursorIndexOfHeightM);
            final String _tmpProductId;
            _tmpProductId = _cursor.getString(_cursorIndexOfProductId);
            final String _tmpProductName;
            _tmpProductName = _cursor.getString(_cursorIndexOfProductName);
            final String _tmpProductCategory;
            _tmpProductCategory = _cursor.getString(_cursorIndexOfProductCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final double _tmpGrossAreaM2;
            _tmpGrossAreaM2 = _cursor.getDouble(_cursorIndexOfGrossAreaM2);
            final int _tmpUnitsRequired;
            _tmpUnitsRequired = _cursor.getInt(_cursorIndexOfUnitsRequired);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpEstimatedTotalCost;
            _tmpEstimatedTotalCost = _cursor.getDouble(_cursorIndexOfEstimatedTotalCost);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ProjectEntity(_tmpId,_tmpProjectName,_tmpRoomName,_tmpRoomType,_tmpLengthM,_tmpWidthM,_tmpHeightM,_tmpProductId,_tmpProductName,_tmpProductCategory,_tmpSurfaceType,_tmpColorHex,_tmpGrossAreaM2,_tmpUnitsRequired,_tmpUnitPrice,_tmpEstimatedTotalCost,_tmpNotes,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getProjectById(final long id,
      final Continuation<? super ProjectEntity> $completion) {
    final String _sql = "SELECT * FROM projects WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProjectEntity>() {
      @Override
      @Nullable
      public ProjectEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectName = CursorUtil.getColumnIndexOrThrow(_cursor, "projectName");
          final int _cursorIndexOfRoomName = CursorUtil.getColumnIndexOrThrow(_cursor, "roomName");
          final int _cursorIndexOfRoomType = CursorUtil.getColumnIndexOrThrow(_cursor, "roomType");
          final int _cursorIndexOfLengthM = CursorUtil.getColumnIndexOrThrow(_cursor, "lengthM");
          final int _cursorIndexOfWidthM = CursorUtil.getColumnIndexOrThrow(_cursor, "widthM");
          final int _cursorIndexOfHeightM = CursorUtil.getColumnIndexOrThrow(_cursor, "heightM");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "productName");
          final int _cursorIndexOfProductCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "productCategory");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfGrossAreaM2 = CursorUtil.getColumnIndexOrThrow(_cursor, "grossAreaM2");
          final int _cursorIndexOfUnitsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "unitsRequired");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfEstimatedTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTotalCost");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final ProjectEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpProjectName;
            _tmpProjectName = _cursor.getString(_cursorIndexOfProjectName);
            final String _tmpRoomName;
            _tmpRoomName = _cursor.getString(_cursorIndexOfRoomName);
            final String _tmpRoomType;
            _tmpRoomType = _cursor.getString(_cursorIndexOfRoomType);
            final double _tmpLengthM;
            _tmpLengthM = _cursor.getDouble(_cursorIndexOfLengthM);
            final double _tmpWidthM;
            _tmpWidthM = _cursor.getDouble(_cursorIndexOfWidthM);
            final double _tmpHeightM;
            _tmpHeightM = _cursor.getDouble(_cursorIndexOfHeightM);
            final String _tmpProductId;
            _tmpProductId = _cursor.getString(_cursorIndexOfProductId);
            final String _tmpProductName;
            _tmpProductName = _cursor.getString(_cursorIndexOfProductName);
            final String _tmpProductCategory;
            _tmpProductCategory = _cursor.getString(_cursorIndexOfProductCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final double _tmpGrossAreaM2;
            _tmpGrossAreaM2 = _cursor.getDouble(_cursorIndexOfGrossAreaM2);
            final int _tmpUnitsRequired;
            _tmpUnitsRequired = _cursor.getInt(_cursorIndexOfUnitsRequired);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpEstimatedTotalCost;
            _tmpEstimatedTotalCost = _cursor.getDouble(_cursorIndexOfEstimatedTotalCost);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new ProjectEntity(_tmpId,_tmpProjectName,_tmpRoomName,_tmpRoomType,_tmpLengthM,_tmpWidthM,_tmpHeightM,_tmpProductId,_tmpProductName,_tmpProductCategory,_tmpSurfaceType,_tmpColorHex,_tmpGrossAreaM2,_tmpUnitsRequired,_tmpUnitPrice,_tmpEstimatedTotalCost,_tmpNotes,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

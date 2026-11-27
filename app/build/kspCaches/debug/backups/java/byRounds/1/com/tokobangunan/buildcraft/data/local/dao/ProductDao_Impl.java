package com.tokobangunan.buildcraft.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tokobangunan.buildcraft.data.local.entity.ProductEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class ProductDao_Impl implements ProductDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity;

  public ProductDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProductEntity = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `products` (`id`,`name`,`brand`,`category`,`surfaceType`,`price`,`unitLabel`,`coveragePerUnit`,`tileDimensionWidthCm`,`tileDimensionLengthCm`,`piecesPerBox`,`colorHex`,`texturePattern`,`stock`,`barcode`,`description`,`finishType`,`suitableRoomsRaw`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getBrand());
        statement.bindString(4, entity.getCategory());
        statement.bindString(5, entity.getSurfaceType());
        statement.bindDouble(6, entity.getPrice());
        statement.bindString(7, entity.getUnitLabel());
        statement.bindDouble(8, entity.getCoveragePerUnit());
        if (entity.getTileDimensionWidthCm() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getTileDimensionWidthCm());
        }
        if (entity.getTileDimensionLengthCm() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getTileDimensionLengthCm());
        }
        if (entity.getPiecesPerBox() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getPiecesPerBox());
        }
        statement.bindString(12, entity.getColorHex());
        statement.bindString(13, entity.getTexturePattern());
        statement.bindLong(14, entity.getStock());
        statement.bindString(15, entity.getBarcode());
        statement.bindString(16, entity.getDescription());
        statement.bindString(17, entity.getFinishType());
        statement.bindString(18, entity.getSuitableRoomsRaw());
      }
    };
  }

  @Override
  public Object insertProducts(final List<ProductEntity> products,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProductEntity.insert(products);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ProductEntity>> getAllProducts() {
    final String _sql = "SELECT * FROM products ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"products"}, new Callable<List<ProductEntity>>() {
      @Override
      @NonNull
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrand = CursorUtil.getColumnIndexOrThrow(_cursor, "brand");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfUnitLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "unitLabel");
          final int _cursorIndexOfCoveragePerUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "coveragePerUnit");
          final int _cursorIndexOfTileDimensionWidthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionWidthCm");
          final int _cursorIndexOfTileDimensionLengthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionLengthCm");
          final int _cursorIndexOfPiecesPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "piecesPerBox");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfTexturePattern = CursorUtil.getColumnIndexOrThrow(_cursor, "texturePattern");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfFinishType = CursorUtil.getColumnIndexOrThrow(_cursor, "finishType");
          final int _cursorIndexOfSuitableRoomsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "suitableRoomsRaw");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrand;
            _tmpBrand = _cursor.getString(_cursorIndexOfBrand);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final String _tmpUnitLabel;
            _tmpUnitLabel = _cursor.getString(_cursorIndexOfUnitLabel);
            final double _tmpCoveragePerUnit;
            _tmpCoveragePerUnit = _cursor.getDouble(_cursorIndexOfCoveragePerUnit);
            final Integer _tmpTileDimensionWidthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionWidthCm)) {
              _tmpTileDimensionWidthCm = null;
            } else {
              _tmpTileDimensionWidthCm = _cursor.getInt(_cursorIndexOfTileDimensionWidthCm);
            }
            final Integer _tmpTileDimensionLengthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionLengthCm)) {
              _tmpTileDimensionLengthCm = null;
            } else {
              _tmpTileDimensionLengthCm = _cursor.getInt(_cursorIndexOfTileDimensionLengthCm);
            }
            final Integer _tmpPiecesPerBox;
            if (_cursor.isNull(_cursorIndexOfPiecesPerBox)) {
              _tmpPiecesPerBox = null;
            } else {
              _tmpPiecesPerBox = _cursor.getInt(_cursorIndexOfPiecesPerBox);
            }
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final String _tmpTexturePattern;
            _tmpTexturePattern = _cursor.getString(_cursorIndexOfTexturePattern);
            final int _tmpStock;
            _tmpStock = _cursor.getInt(_cursorIndexOfStock);
            final String _tmpBarcode;
            _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpFinishType;
            _tmpFinishType = _cursor.getString(_cursorIndexOfFinishType);
            final String _tmpSuitableRoomsRaw;
            _tmpSuitableRoomsRaw = _cursor.getString(_cursorIndexOfSuitableRoomsRaw);
            _item = new ProductEntity(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSurfaceType,_tmpPrice,_tmpUnitLabel,_tmpCoveragePerUnit,_tmpTileDimensionWidthCm,_tmpTileDimensionLengthCm,_tmpPiecesPerBox,_tmpColorHex,_tmpTexturePattern,_tmpStock,_tmpBarcode,_tmpDescription,_tmpFinishType,_tmpSuitableRoomsRaw);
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
  public Object getProductById(final String id,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrand = CursorUtil.getColumnIndexOrThrow(_cursor, "brand");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfUnitLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "unitLabel");
          final int _cursorIndexOfCoveragePerUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "coveragePerUnit");
          final int _cursorIndexOfTileDimensionWidthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionWidthCm");
          final int _cursorIndexOfTileDimensionLengthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionLengthCm");
          final int _cursorIndexOfPiecesPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "piecesPerBox");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfTexturePattern = CursorUtil.getColumnIndexOrThrow(_cursor, "texturePattern");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfFinishType = CursorUtil.getColumnIndexOrThrow(_cursor, "finishType");
          final int _cursorIndexOfSuitableRoomsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "suitableRoomsRaw");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrand;
            _tmpBrand = _cursor.getString(_cursorIndexOfBrand);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final String _tmpUnitLabel;
            _tmpUnitLabel = _cursor.getString(_cursorIndexOfUnitLabel);
            final double _tmpCoveragePerUnit;
            _tmpCoveragePerUnit = _cursor.getDouble(_cursorIndexOfCoveragePerUnit);
            final Integer _tmpTileDimensionWidthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionWidthCm)) {
              _tmpTileDimensionWidthCm = null;
            } else {
              _tmpTileDimensionWidthCm = _cursor.getInt(_cursorIndexOfTileDimensionWidthCm);
            }
            final Integer _tmpTileDimensionLengthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionLengthCm)) {
              _tmpTileDimensionLengthCm = null;
            } else {
              _tmpTileDimensionLengthCm = _cursor.getInt(_cursorIndexOfTileDimensionLengthCm);
            }
            final Integer _tmpPiecesPerBox;
            if (_cursor.isNull(_cursorIndexOfPiecesPerBox)) {
              _tmpPiecesPerBox = null;
            } else {
              _tmpPiecesPerBox = _cursor.getInt(_cursorIndexOfPiecesPerBox);
            }
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final String _tmpTexturePattern;
            _tmpTexturePattern = _cursor.getString(_cursorIndexOfTexturePattern);
            final int _tmpStock;
            _tmpStock = _cursor.getInt(_cursorIndexOfStock);
            final String _tmpBarcode;
            _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpFinishType;
            _tmpFinishType = _cursor.getString(_cursorIndexOfFinishType);
            final String _tmpSuitableRoomsRaw;
            _tmpSuitableRoomsRaw = _cursor.getString(_cursorIndexOfSuitableRoomsRaw);
            _result = new ProductEntity(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSurfaceType,_tmpPrice,_tmpUnitLabel,_tmpCoveragePerUnit,_tmpTileDimensionWidthCm,_tmpTileDimensionLengthCm,_tmpPiecesPerBox,_tmpColorHex,_tmpTexturePattern,_tmpStock,_tmpBarcode,_tmpDescription,_tmpFinishType,_tmpSuitableRoomsRaw);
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

  @Override
  public Object getProductByBarcode(final String barcode,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE barcode = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, barcode);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrand = CursorUtil.getColumnIndexOrThrow(_cursor, "brand");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfUnitLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "unitLabel");
          final int _cursorIndexOfCoveragePerUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "coveragePerUnit");
          final int _cursorIndexOfTileDimensionWidthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionWidthCm");
          final int _cursorIndexOfTileDimensionLengthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionLengthCm");
          final int _cursorIndexOfPiecesPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "piecesPerBox");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfTexturePattern = CursorUtil.getColumnIndexOrThrow(_cursor, "texturePattern");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfFinishType = CursorUtil.getColumnIndexOrThrow(_cursor, "finishType");
          final int _cursorIndexOfSuitableRoomsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "suitableRoomsRaw");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrand;
            _tmpBrand = _cursor.getString(_cursorIndexOfBrand);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final String _tmpUnitLabel;
            _tmpUnitLabel = _cursor.getString(_cursorIndexOfUnitLabel);
            final double _tmpCoveragePerUnit;
            _tmpCoveragePerUnit = _cursor.getDouble(_cursorIndexOfCoveragePerUnit);
            final Integer _tmpTileDimensionWidthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionWidthCm)) {
              _tmpTileDimensionWidthCm = null;
            } else {
              _tmpTileDimensionWidthCm = _cursor.getInt(_cursorIndexOfTileDimensionWidthCm);
            }
            final Integer _tmpTileDimensionLengthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionLengthCm)) {
              _tmpTileDimensionLengthCm = null;
            } else {
              _tmpTileDimensionLengthCm = _cursor.getInt(_cursorIndexOfTileDimensionLengthCm);
            }
            final Integer _tmpPiecesPerBox;
            if (_cursor.isNull(_cursorIndexOfPiecesPerBox)) {
              _tmpPiecesPerBox = null;
            } else {
              _tmpPiecesPerBox = _cursor.getInt(_cursorIndexOfPiecesPerBox);
            }
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final String _tmpTexturePattern;
            _tmpTexturePattern = _cursor.getString(_cursorIndexOfTexturePattern);
            final int _tmpStock;
            _tmpStock = _cursor.getInt(_cursorIndexOfStock);
            final String _tmpBarcode;
            _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpFinishType;
            _tmpFinishType = _cursor.getString(_cursorIndexOfFinishType);
            final String _tmpSuitableRoomsRaw;
            _tmpSuitableRoomsRaw = _cursor.getString(_cursorIndexOfSuitableRoomsRaw);
            _result = new ProductEntity(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSurfaceType,_tmpPrice,_tmpUnitLabel,_tmpCoveragePerUnit,_tmpTileDimensionWidthCm,_tmpTileDimensionLengthCm,_tmpPiecesPerBox,_tmpColorHex,_tmpTexturePattern,_tmpStock,_tmpBarcode,_tmpDescription,_tmpFinishType,_tmpSuitableRoomsRaw);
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

  @Override
  public Flow<List<ProductEntity>> getProductsByCategory(final String category) {
    final String _sql = "SELECT * FROM products WHERE category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"products"}, new Callable<List<ProductEntity>>() {
      @Override
      @NonNull
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrand = CursorUtil.getColumnIndexOrThrow(_cursor, "brand");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfUnitLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "unitLabel");
          final int _cursorIndexOfCoveragePerUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "coveragePerUnit");
          final int _cursorIndexOfTileDimensionWidthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionWidthCm");
          final int _cursorIndexOfTileDimensionLengthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionLengthCm");
          final int _cursorIndexOfPiecesPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "piecesPerBox");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfTexturePattern = CursorUtil.getColumnIndexOrThrow(_cursor, "texturePattern");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfFinishType = CursorUtil.getColumnIndexOrThrow(_cursor, "finishType");
          final int _cursorIndexOfSuitableRoomsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "suitableRoomsRaw");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrand;
            _tmpBrand = _cursor.getString(_cursorIndexOfBrand);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final String _tmpUnitLabel;
            _tmpUnitLabel = _cursor.getString(_cursorIndexOfUnitLabel);
            final double _tmpCoveragePerUnit;
            _tmpCoveragePerUnit = _cursor.getDouble(_cursorIndexOfCoveragePerUnit);
            final Integer _tmpTileDimensionWidthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionWidthCm)) {
              _tmpTileDimensionWidthCm = null;
            } else {
              _tmpTileDimensionWidthCm = _cursor.getInt(_cursorIndexOfTileDimensionWidthCm);
            }
            final Integer _tmpTileDimensionLengthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionLengthCm)) {
              _tmpTileDimensionLengthCm = null;
            } else {
              _tmpTileDimensionLengthCm = _cursor.getInt(_cursorIndexOfTileDimensionLengthCm);
            }
            final Integer _tmpPiecesPerBox;
            if (_cursor.isNull(_cursorIndexOfPiecesPerBox)) {
              _tmpPiecesPerBox = null;
            } else {
              _tmpPiecesPerBox = _cursor.getInt(_cursorIndexOfPiecesPerBox);
            }
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final String _tmpTexturePattern;
            _tmpTexturePattern = _cursor.getString(_cursorIndexOfTexturePattern);
            final int _tmpStock;
            _tmpStock = _cursor.getInt(_cursorIndexOfStock);
            final String _tmpBarcode;
            _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpFinishType;
            _tmpFinishType = _cursor.getString(_cursorIndexOfFinishType);
            final String _tmpSuitableRoomsRaw;
            _tmpSuitableRoomsRaw = _cursor.getString(_cursorIndexOfSuitableRoomsRaw);
            _item = new ProductEntity(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSurfaceType,_tmpPrice,_tmpUnitLabel,_tmpCoveragePerUnit,_tmpTileDimensionWidthCm,_tmpTileDimensionLengthCm,_tmpPiecesPerBox,_tmpColorHex,_tmpTexturePattern,_tmpStock,_tmpBarcode,_tmpDescription,_tmpFinishType,_tmpSuitableRoomsRaw);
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
  public Flow<List<ProductEntity>> searchProducts(final String query) {
    final String _sql = "\n"
            + "        SELECT * FROM products \n"
            + "        WHERE name LIKE '%' || ? || '%' \n"
            + "           OR brand LIKE '%' || ? || '%' \n"
            + "           OR description LIKE '%' || ? || '%'\n"
            + "           OR barcode = ?\n"
            + "        ORDER BY name ASC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    _argIndex = 3;
    _statement.bindString(_argIndex, query);
    _argIndex = 4;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"products"}, new Callable<List<ProductEntity>>() {
      @Override
      @NonNull
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrand = CursorUtil.getColumnIndexOrThrow(_cursor, "brand");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSurfaceType = CursorUtil.getColumnIndexOrThrow(_cursor, "surfaceType");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfUnitLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "unitLabel");
          final int _cursorIndexOfCoveragePerUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "coveragePerUnit");
          final int _cursorIndexOfTileDimensionWidthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionWidthCm");
          final int _cursorIndexOfTileDimensionLengthCm = CursorUtil.getColumnIndexOrThrow(_cursor, "tileDimensionLengthCm");
          final int _cursorIndexOfPiecesPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "piecesPerBox");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfTexturePattern = CursorUtil.getColumnIndexOrThrow(_cursor, "texturePattern");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfFinishType = CursorUtil.getColumnIndexOrThrow(_cursor, "finishType");
          final int _cursorIndexOfSuitableRoomsRaw = CursorUtil.getColumnIndexOrThrow(_cursor, "suitableRoomsRaw");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrand;
            _tmpBrand = _cursor.getString(_cursorIndexOfBrand);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSurfaceType;
            _tmpSurfaceType = _cursor.getString(_cursorIndexOfSurfaceType);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final String _tmpUnitLabel;
            _tmpUnitLabel = _cursor.getString(_cursorIndexOfUnitLabel);
            final double _tmpCoveragePerUnit;
            _tmpCoveragePerUnit = _cursor.getDouble(_cursorIndexOfCoveragePerUnit);
            final Integer _tmpTileDimensionWidthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionWidthCm)) {
              _tmpTileDimensionWidthCm = null;
            } else {
              _tmpTileDimensionWidthCm = _cursor.getInt(_cursorIndexOfTileDimensionWidthCm);
            }
            final Integer _tmpTileDimensionLengthCm;
            if (_cursor.isNull(_cursorIndexOfTileDimensionLengthCm)) {
              _tmpTileDimensionLengthCm = null;
            } else {
              _tmpTileDimensionLengthCm = _cursor.getInt(_cursorIndexOfTileDimensionLengthCm);
            }
            final Integer _tmpPiecesPerBox;
            if (_cursor.isNull(_cursorIndexOfPiecesPerBox)) {
              _tmpPiecesPerBox = null;
            } else {
              _tmpPiecesPerBox = _cursor.getInt(_cursorIndexOfPiecesPerBox);
            }
            final String _tmpColorHex;
            _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
            final String _tmpTexturePattern;
            _tmpTexturePattern = _cursor.getString(_cursorIndexOfTexturePattern);
            final int _tmpStock;
            _tmpStock = _cursor.getInt(_cursorIndexOfStock);
            final String _tmpBarcode;
            _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpFinishType;
            _tmpFinishType = _cursor.getString(_cursorIndexOfFinishType);
            final String _tmpSuitableRoomsRaw;
            _tmpSuitableRoomsRaw = _cursor.getString(_cursorIndexOfSuitableRoomsRaw);
            _item = new ProductEntity(_tmpId,_tmpName,_tmpBrand,_tmpCategory,_tmpSurfaceType,_tmpPrice,_tmpUnitLabel,_tmpCoveragePerUnit,_tmpTileDimensionWidthCm,_tmpTileDimensionLengthCm,_tmpPiecesPerBox,_tmpColorHex,_tmpTexturePattern,_tmpStock,_tmpBarcode,_tmpDescription,_tmpFinishType,_tmpSuitableRoomsRaw);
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
  public Object getProductCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM products";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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

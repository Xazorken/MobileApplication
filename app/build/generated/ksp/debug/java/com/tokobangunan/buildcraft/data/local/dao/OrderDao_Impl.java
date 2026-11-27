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
import com.tokobangunan.buildcraft.data.local.entity.OrderEntity;
import java.lang.Class;
import java.lang.Exception;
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
public final class OrderDao_Impl implements OrderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<OrderEntity> __insertionAdapterOfOrderEntity;

  public OrderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfOrderEntity = new EntityInsertionAdapter<OrderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `orders` (`orderId`,`storeBranchName`,`pickupDate`,`customerName`,`customerPhone`,`totalItems`,`totalAmount`,`orderStatus`,`qrCodePayload`,`orderSummaryJson`,`notes`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OrderEntity entity) {
        statement.bindString(1, entity.getOrderId());
        statement.bindString(2, entity.getStoreBranchName());
        statement.bindString(3, entity.getPickupDate());
        statement.bindString(4, entity.getCustomerName());
        statement.bindString(5, entity.getCustomerPhone());
        statement.bindLong(6, entity.getTotalItems());
        statement.bindDouble(7, entity.getTotalAmount());
        statement.bindString(8, entity.getOrderStatus());
        statement.bindString(9, entity.getQrCodePayload());
        statement.bindString(10, entity.getOrderSummaryJson());
        statement.bindString(11, entity.getNotes());
        statement.bindLong(12, entity.getCreatedAt());
      }
    };
  }

  @Override
  public Object insertOrder(final OrderEntity order, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfOrderEntity.insert(order);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<OrderEntity>> getAllOrders() {
    final String _sql = "SELECT * FROM orders ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"orders"}, new Callable<List<OrderEntity>>() {
      @Override
      @NonNull
      public List<OrderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "orderId");
          final int _cursorIndexOfStoreBranchName = CursorUtil.getColumnIndexOrThrow(_cursor, "storeBranchName");
          final int _cursorIndexOfPickupDate = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupDate");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfTotalItems = CursorUtil.getColumnIndexOrThrow(_cursor, "totalItems");
          final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalAmount");
          final int _cursorIndexOfOrderStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "orderStatus");
          final int _cursorIndexOfQrCodePayload = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCodePayload");
          final int _cursorIndexOfOrderSummaryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "orderSummaryJson");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<OrderEntity> _result = new ArrayList<OrderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final OrderEntity _item;
            final String _tmpOrderId;
            _tmpOrderId = _cursor.getString(_cursorIndexOfOrderId);
            final String _tmpStoreBranchName;
            _tmpStoreBranchName = _cursor.getString(_cursorIndexOfStoreBranchName);
            final String _tmpPickupDate;
            _tmpPickupDate = _cursor.getString(_cursorIndexOfPickupDate);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final int _tmpTotalItems;
            _tmpTotalItems = _cursor.getInt(_cursorIndexOfTotalItems);
            final double _tmpTotalAmount;
            _tmpTotalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
            final String _tmpOrderStatus;
            _tmpOrderStatus = _cursor.getString(_cursorIndexOfOrderStatus);
            final String _tmpQrCodePayload;
            _tmpQrCodePayload = _cursor.getString(_cursorIndexOfQrCodePayload);
            final String _tmpOrderSummaryJson;
            _tmpOrderSummaryJson = _cursor.getString(_cursorIndexOfOrderSummaryJson);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new OrderEntity(_tmpOrderId,_tmpStoreBranchName,_tmpPickupDate,_tmpCustomerName,_tmpCustomerPhone,_tmpTotalItems,_tmpTotalAmount,_tmpOrderStatus,_tmpQrCodePayload,_tmpOrderSummaryJson,_tmpNotes,_tmpCreatedAt);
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
  public Object getOrderById(final String orderId,
      final Continuation<? super OrderEntity> $completion) {
    final String _sql = "SELECT * FROM orders WHERE orderId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, orderId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<OrderEntity>() {
      @Override
      @Nullable
      public OrderEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "orderId");
          final int _cursorIndexOfStoreBranchName = CursorUtil.getColumnIndexOrThrow(_cursor, "storeBranchName");
          final int _cursorIndexOfPickupDate = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupDate");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfTotalItems = CursorUtil.getColumnIndexOrThrow(_cursor, "totalItems");
          final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalAmount");
          final int _cursorIndexOfOrderStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "orderStatus");
          final int _cursorIndexOfQrCodePayload = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCodePayload");
          final int _cursorIndexOfOrderSummaryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "orderSummaryJson");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final OrderEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpOrderId;
            _tmpOrderId = _cursor.getString(_cursorIndexOfOrderId);
            final String _tmpStoreBranchName;
            _tmpStoreBranchName = _cursor.getString(_cursorIndexOfStoreBranchName);
            final String _tmpPickupDate;
            _tmpPickupDate = _cursor.getString(_cursorIndexOfPickupDate);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final int _tmpTotalItems;
            _tmpTotalItems = _cursor.getInt(_cursorIndexOfTotalItems);
            final double _tmpTotalAmount;
            _tmpTotalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
            final String _tmpOrderStatus;
            _tmpOrderStatus = _cursor.getString(_cursorIndexOfOrderStatus);
            final String _tmpQrCodePayload;
            _tmpQrCodePayload = _cursor.getString(_cursorIndexOfQrCodePayload);
            final String _tmpOrderSummaryJson;
            _tmpOrderSummaryJson = _cursor.getString(_cursorIndexOfOrderSummaryJson);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new OrderEntity(_tmpOrderId,_tmpStoreBranchName,_tmpPickupDate,_tmpCustomerName,_tmpCustomerPhone,_tmpTotalItems,_tmpTotalAmount,_tmpOrderStatus,_tmpQrCodePayload,_tmpOrderSummaryJson,_tmpNotes,_tmpCreatedAt);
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

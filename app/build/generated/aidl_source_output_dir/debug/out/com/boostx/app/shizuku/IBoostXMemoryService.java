/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: /home/ahmedrafin/opt/android-sdk/build-tools/36.0.0/aidl -p/home/ahmedrafin/opt/android-sdk/platforms/android-37.2/framework.aidl -o/media/ahmedrafin/New\\ Volume/planed\\ projects/BoostX/app/build/generated/aidl_source_output_dir/debug/out -I/media/ahmedrafin/New\\ Volume/planed\\ projects/BoostX/app/src/main/aidl -I/media/ahmedrafin/New\\ Volume/planed\\ projects/BoostX/app/src/debug/aidl -I/home/ahmedrafin/.gradle/caches/9.8.2/transforms/085a0ac9ec418b122f5fa4c581969bc4/transformed/core-1.19.1/aidl -I/home/ahmedrafin/.gradle/caches/9.8.2/transforms/733943985eefbce820884a4063006615/transformed/versionedparcelable-1.1.1/aidl -d/tmp/aidl10587429595955077309.d /media/ahmedrafin/New\\ Volume/planed\\ projects/BoostX/app/src/main/aidl/com/boostx/app/shizuku/IBoostXMemoryService.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package com.boostx.app.shizuku;
public interface IBoostXMemoryService extends android.os.IInterface
{
  /** Default implementation for IBoostXMemoryService. */
  public static class Default implements com.boostx.app.shizuku.IBoostXMemoryService
  {
    @Override public void destroy() throws android.os.RemoteException
    {
    }
    @Override public java.lang.String readDumpsysMeminfo() throws android.os.RemoteException
    {
      return null;
    }
    @Override public boolean forceStopPackage(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    @Override public boolean sendTrimMemory(java.lang.String processOrPackage, java.lang.String level) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements com.boostx.app.shizuku.IBoostXMemoryService
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an com.boostx.app.shizuku.IBoostXMemoryService interface,
     * generating a proxy if needed.
     */
    public static com.boostx.app.shizuku.IBoostXMemoryService asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof com.boostx.app.shizuku.IBoostXMemoryService))) {
        return ((com.boostx.app.shizuku.IBoostXMemoryService)iin);
      }
      return new com.boostx.app.shizuku.IBoostXMemoryService.Stub.Proxy(obj);
    }
    @Override public android.os.IBinder asBinder()
    {
      return this;
    }
    @Override public boolean onTransact(int code, android.os.Parcel data, android.os.Parcel reply, int flags) throws android.os.RemoteException
    {
      java.lang.String descriptor = DESCRIPTOR;
      if (code >= android.os.IBinder.FIRST_CALL_TRANSACTION && code <= android.os.IBinder.LAST_CALL_TRANSACTION) {
        data.enforceInterface(descriptor);
      }
      if (code == INTERFACE_TRANSACTION) {
        reply.writeString(descriptor);
        return true;
      }
      switch (code)
      {
        case TRANSACTION_destroy:
        {
          this.destroy();
          reply.writeNoException();
          break;
        }
        case TRANSACTION_readDumpsysMeminfo:
        {
          java.lang.String _result = this.readDumpsysMeminfo();
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_forceStopPackage:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.forceStopPackage(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_sendTrimMemory:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.sendTrimMemory(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements com.boostx.app.shizuku.IBoostXMemoryService
    {
      private android.os.IBinder mRemote;
      Proxy(android.os.IBinder remote)
      {
        mRemote = remote;
      }
      @Override public android.os.IBinder asBinder()
      {
        return mRemote;
      }
      public java.lang.String getInterfaceDescriptor()
      {
        return DESCRIPTOR;
      }
      @Override public void destroy() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_destroy, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      @Override public java.lang.String readDumpsysMeminfo() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_readDumpsysMeminfo, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      @Override public boolean forceStopPackage(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_forceStopPackage, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      @Override public boolean sendTrimMemory(java.lang.String processOrPackage, java.lang.String level) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(processOrPackage);
          _data.writeString(level);
          boolean _status = mRemote.transact(Stub.TRANSACTION_sendTrimMemory, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
    }
    static final int TRANSACTION_destroy = (android.os.IBinder.FIRST_CALL_TRANSACTION + 16777114);
    static final int TRANSACTION_readDumpsysMeminfo = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_forceStopPackage = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_sendTrimMemory = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "com.boostx.app.shizuku.IBoostXMemoryService";
  public void destroy() throws android.os.RemoteException;
  public java.lang.String readDumpsysMeminfo() throws android.os.RemoteException;
  public boolean forceStopPackage(java.lang.String packageName) throws android.os.RemoteException;
  public boolean sendTrimMemory(java.lang.String processOrPackage, java.lang.String level) throws android.os.RemoteException;
}

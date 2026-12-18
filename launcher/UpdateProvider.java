package local.sever.rio;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Non-exported. Only the exact APK URI is shared, with a temporary read grant. */
public final class UpdateProvider extends ContentProvider {
 static final String MIME="application/vnd.android.package-archive";
 static final Uri APK=Uri.parse("content://local.sever.rio.update/Drivee.apk");
 static File file(Context context){return new File(context.getCacheDir(),"sever-update.apk");}
 public boolean onCreate(){return true;}
 public String getType(Uri uri){return APK.equals(uri)?MIME:null;}
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  if(!APK.equals(uri)||!"r".equals(mode))throw new FileNotFoundException();
  return ParcelFileDescriptor.open(file(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Cursor query(Uri uri,String[] cols,String selection,String[] args,String order){
  if(!APK.equals(uri))return null;
  if(cols==null)cols=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
  MatrixCursor c=new MatrixCursor(cols);Object[] row=new Object[cols.length];
  for(int i=0;i<cols.length;i++){
   if(OpenableColumns.SIZE.equals(cols[i]))row[i]=file(getContext()).length();
   if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]="Drivee.apk";
  }
  c.addRow(row);return c;
 }
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
 public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}

package com.aistudyplanner.app.utils;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.core.content.FileProvider;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Core file operations — create, read, write, copy, move, delete, list, export
// Uses app-specific external storage; no WRITE_EXTERNAL_STORAGE needed on API 29+
public class FileManager {

    public static class FileInfo {
        public final File file;
        public final String name;
        public final String extension;
        public final long size;
        public final String sizeFormatted;
        public final long lastModified;
        public final String mimeType;
        public final boolean isDirectory;

        public FileInfo(File file) {
            this.file = file;
            this.name = file.getName();
            this.extension = StorageHelper.getFileExtension(name);
            this.size = file.isDirectory() ? 0 : file.length();
            this.sizeFormatted = file.isDirectory()
                    ? StorageHelper.formatFileSize(StorageHelper.getFolderSize(file))
                    : StorageHelper.formatFileSize(size);
            this.lastModified = file.lastModified();
            this.mimeType = StorageHelper.getMimeType(name);
            this.isDirectory = file.isDirectory();
        }
    }

    public static File createFile(File parentDir, String fileName) throws IOException {
        StorageHelper.ensureDirectoryExists(parentDir);
        File file = new File(parentDir, fileName);
        if (file.createNewFile()) return file;
        return file;
    }

    public static File createTextFile(Context context, String title, String content) throws IOException {
        File dir = StorageHelper.getNotesDir(context);
        String name = title.replaceAll("[^a-zA-Z0-9\\-_]", "_") + ".txt";
        File file = new File(dir, name);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    public static boolean writeToFile(File file, String content) {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String readFileContents(File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file)))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public static boolean deleteFile(File file) {
        return file != null && file.exists() && file.delete();
    }

    public static List<FileInfo> listFiles(File directory) {
        return listFiles(directory, null, SortBy.DATE_DESC);
    }

    public static List<FileInfo> listFiles(File directory, String extensionFilter) {
        return listFiles(directory, extensionFilter, SortBy.DATE_DESC);
    }

    public static List<FileInfo> listFiles(File directory, String extensionFilter, SortBy sortBy) {
        List<FileInfo> result = new ArrayList<>();
        if (directory == null || !directory.exists()) return result;

        File[] files = directory.listFiles();
        if (files == null) return result;

        for (File f : files) {
            if (extensionFilter != null && !extensionFilter.isEmpty()) {
                if (f.isDirectory()) continue;
                if (!f.getName().toLowerCase().endsWith(extensionFilter.toLowerCase())) continue;
            }
            result.add(new FileInfo(f));
        }

        sortFiles(result, sortBy);
        return result;
    }

    public enum SortBy { NAME_ASC, NAME_DESC, DATE_ASC, DATE_DESC, SIZE_ASC, SIZE_DESC }

    private static void sortFiles(List<FileInfo> list, SortBy sortBy) {
        Comparator<FileInfo> comp;
        switch (sortBy) {
            case NAME_ASC:
                comp = (a, b) -> a.name.compareToIgnoreCase(b.name);
                break;
            case NAME_DESC:
                comp = (a, b) -> b.name.compareToIgnoreCase(a.name);
                break;
            case DATE_ASC:
                comp = (a, b) -> Long.compare(a.lastModified, b.lastModified);
                break;
            case DATE_DESC:
                comp = (a, b) -> Long.compare(b.lastModified, a.lastModified);
                break;
            case SIZE_ASC:
                comp = (a, b) -> Long.compare(a.size, b.size);
                break;
            case SIZE_DESC:
                comp = (a, b) -> Long.compare(b.size, a.size);
                break;
            default:
                comp = (a, b) -> Long.compare(b.lastModified, a.lastModified);
        }
        Collections.sort(list, comp);
    }

    public static boolean copyFile(File source, File dest) {
        try (FileInputStream inStream = new FileInputStream(source);
             FileOutputStream outStream = new FileOutputStream(dest);
             FileChannel inChannel = inStream.getChannel();
             FileChannel outChannel = outStream.getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean copyStreamToFile(InputStream inputStream, File destFile) throws IOException {
        StorageHelper.ensureDirectoryExists(destFile.getParentFile());
        try (OutputStream out = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            return true;
        }
    }

    public static boolean moveFile(File source, File dest) {
        if (source.renameTo(dest)) return true;
        if (copyFile(source, dest)) {
            source.delete();
            return true;
        }
        return false;
    }

    public static boolean exportToDownloads(Context context, File file) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, file.getName());
            values.put(MediaStore.Downloads.MIME_TYPE, StorageHelper.getMimeType(file.getName()));
            values.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return false;

            try (OutputStream out = context.getContentResolver().openOutputStream(uri);
                 FileInputStream in = new FileInputStream(file)) {
                if (out == null) return false;
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                context.getContentResolver().update(uri, values, null, null);
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        } else {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File dest = new File(downloadsDir, file.getName());
            return copyFile(file, dest);
        }
    }

    public static void openFile(Context context, File file) {
        Uri uri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);
        } else {
            uri = Uri.fromFile(file);
        }

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, StorageHelper.getMimeType(file.getName()));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        }
    }

    public static String getUniqueFileName(File dir, String baseName, String extension) {
        File file = new File(dir, baseName + extension);
        if (!file.exists()) return baseName + extension;
        int counter = 1;
        while (new File(dir, baseName + "_(" + counter + ")" + extension).exists()) {
            counter++;
        }
        return baseName + "_(" + counter + ")" + extension;
    }

    public static boolean renameFile(File file, String newName) {
        File newFile = new File(file.getParent(), newName);
        return file.renameTo(newFile);
    }

    public static boolean saveUriToFile(Context context, Uri sourceUri, File destFile) {
        try (InputStream inputStream = context.getContentResolver().openInputStream(sourceUri)) {
            if (inputStream == null) return false;
            return copyStreamToFile(inputStream, destFile);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String getFileNameFromUri(Context context, Uri uri) {
        String name = null;
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0) name = cursor.getString(idx);
                }
            } catch (Exception ignored) {}
        }
        if (name == null) name = uri.getLastPathSegment();
        return name != null ? name : "unknown_file";
    }
}

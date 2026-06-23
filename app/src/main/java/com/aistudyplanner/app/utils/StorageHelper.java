package com.aistudyplanner.app.utils;

import android.content.Context;
import android.os.Environment;
import android.os.StatFs;

import java.io.File;
import java.text.DecimalFormat;

// Storage utilities — capacity stats, file size formatting, MIME detection, directory paths
public class StorageHelper {

    public static class StorageStats {
        public final long totalBytes;
        public final long freeBytes;
        public final long usedBytes;

        public StorageStats(long total, long free) {
            this.totalBytes = total;
            this.freeBytes = free;
            this.usedBytes = total - free;
        }
    }

    public static boolean isExternalStorageWritable() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    public static boolean isExternalStorageReadable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state)
                || Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }

    public static boolean isFileExists(String path) {
        return path != null && new File(path).exists();
    }

    public static boolean ensureDirectoryExists(File dir) {
        return dir != null && (dir.exists() || dir.mkdirs());
    }

    public static File getInternalFilesDir(Context context) {
        return context.getFilesDir();
    }

    public static File getExternalFilesDir(Context context) {
        return context.getExternalFilesDir(null);
    }

    public static File getCacheDir(Context context) {
        return context.getCacheDir();
    }

    public static File getNotesDir(Context context) {
        File dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Notes");
        ensureDirectoryExists(dir);
        return dir;
    }

    public static File getDownloadsDir(Context context) {
        File dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "StudyPlanner");
        ensureDirectoryExists(dir);
        return dir;
    }

    public static File getExportsDir(Context context) {
        File dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Exports");
        ensureDirectoryExists(dir);
        return dir;
    }

    public static File getTempDir(Context context) {
        File dir = new File(context.getCacheDir(), "temp");
        ensureDirectoryExists(dir);
        return dir;
    }

    public static StorageStats getInternalStorageStats() {
        StatFs stat = new StatFs(Environment.getDataDirectory().getAbsolutePath());
        return new StorageStats(
                stat.getTotalBytes(),
                stat.getAvailableBytes()
        );
    }

    public static StorageStats getExternalStorageStats() {
        if (!isExternalStorageReadable()) return new StorageStats(0, 0);
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getAbsolutePath());
        return new StorageStats(
                stat.getTotalBytes(),
                stat.getAvailableBytes()
        );
    }

    public static String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return (dot >= 0) ? fileName.substring(dot).toLowerCase() : "";
    }

    public static String getMimeType(String fileName) {
        if (fileName == null) return "*/*";
        String ext = getFileExtension(fileName);
        switch (ext) {
            case ".txt": return "text/plain";
            case ".pdf": return "application/pdf";
            case ".jpg": case ".jpeg": return "image/jpeg";
            case ".png": return "image/png";
            case ".gif": return "image/gif";
            case ".doc": return "application/msword";
            case ".docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case ".xls": return "application/vnd.ms-excel";
            case ".xlsx": return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case ".ppt": case ".pptx": return "application/vnd.ms-powerpoint";
            case ".csv": return "text/csv";
            case ".json": return "application/json";
            case ".xml": return "application/xml";
            case ".zip": return "application/zip";
            case ".mp3": return "audio/mpeg";
            case ".mp4": return "video/mp4";
            default: return "*/*";
        }
    }

    public static String formatFileSize(long bytes) {
        if (bytes <= 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB"};
        int unitIndex = (int) (Math.log10(bytes) / Math.log10(1024));
        double size = bytes / Math.pow(1024, unitIndex);
        DecimalFormat df = new DecimalFormat(size >= 100 ? "0" : "0.0");
        return df.format(size) + " " + units[unitIndex];
    }

    public static long getFolderSize(File dir) {
        long size = 0;
        if (dir == null || !dir.exists()) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        for (File f : files) {
            if (f.isDirectory()) size += getFolderSize(f);
            else size += f.length();
        }
        return size;
    }

    public static boolean deleteRecursive(File file) {
        if (file == null) return false;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        return file.delete();
    }
}

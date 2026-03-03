package org.zou.util;

import java.util.Set;

public final class FilePreviewUtil {
    private static final Set<String> PREVIEW_SUFFIX = Set.of(
            "jpg","jpeg","png","gif","bmp","webp","ico",
            "pdf","txt","html","htm"
    );
    public static boolean canPreview(String suffix){
        return PREVIEW_SUFFIX.contains(suffix.toLowerCase());
    }
}

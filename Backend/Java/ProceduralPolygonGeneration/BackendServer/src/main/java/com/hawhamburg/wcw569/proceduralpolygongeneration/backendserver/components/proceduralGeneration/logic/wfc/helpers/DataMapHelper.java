package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;


public abstract class DataMapHelper {
    protected static String filetype = "";

    /**
     * adds the file extension to a name
     * @param name the name to use
     * @return the name plus the file appendix (e.g. 'name.png')
     */
    protected static String resolve(String name){
        String extension = getFileExtension();
        if (extension.isEmpty()) return name;

        return name + "." + getFileExtension();
    }

    /**
     * Getter
     * @return the file extension name
     */
    protected static String getFileExtension(){
        return DataMapHelper.filetype;
    }

    /**
     * Sets the filetype to the substring after the last dot (= extension)
     * @param filetype the preferred filetype
     */
    protected static void setFiletype(String filetype) {
        int lastDot = filetype.lastIndexOf('.');
        DataMapHelper.filetype = filetype.substring(lastDot + 1);
        //TODO: fix static context overwriting filetype
        throw new RuntimeException("filetype will be overwritten shortly");
    }
}

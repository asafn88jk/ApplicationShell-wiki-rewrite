package com.jetv3.ibmi.examples;

import com.ibm.as400.access.*;

public final class RecordFormatInspect {
  public static void main(String[] args) throws Exception {
    AS400 system = new AS400(args[0], args[1], args[2].toCharArray());
    String path = "/QSYS.LIB/" + args[3] + ".LIB/" + args[4] + ".FILE";

    AS400FileRecordDescription desc = new AS400FileRecordDescription(system, path);
    RecordFormat[] formats = desc.retrieveRecordFormat();

    for (RecordFormat f : formats) {
      System.out.println("Record format: " + f.getName());
      for (FieldDescription fd : f.getFieldDescriptions()) {
        System.out.printf("  %-10s %-35s length=%d text=%s%n",
          fd.getFieldName(), fd.getDataType().getClass().getSimpleName(), fd.getLength(), fd.getTextDescription());
      }
    }
    system.disconnectAllServices();
  }
}

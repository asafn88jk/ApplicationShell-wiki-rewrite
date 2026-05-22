package com.jetv3.ibmi.examples;

import com.ibm.as400.access.AS400Text;
import java.util.HexFormat;

public final class HebrewCcsidDecodeProbe {
  public static void main(String[] args) {
    byte[] bytes = HexFormat.of().parseHex(args[0].replace(" ", ""));
    int length = bytes.length;

    int[] candidateCcsids = {424, 62211, 65535};
    for (int ccsid : candidateCcsids) {
      try {
        if (ccsid == 65535) {
          System.out.printf("CCSID %d: binary/unknown; keep raw hex=%s%n", ccsid, HexFormat.of().formatHex(bytes));
          continue;
        }
        AS400Text text = new AS400Text(length, ccsid);
        Object decoded = text.toObject(bytes);
        System.out.printf("CCSID %d: [%s]%n", ccsid, decoded);
      } catch (Exception e) {
        System.out.printf("CCSID %d failed: %s%n", ccsid, e.getMessage());
      }
    }
  }
}

# Hebrew Decode Fixture Requirements

Create fixtures with:

- raw EBCDIC bytes for a short Hebrew-only value
- mixed Hebrew + numbers
- mixed Hebrew + Latin
- field tagged CCSID 424
- alternate expected decode with 62211
- field tagged CCSID 65535 expected to remain binary/unknown

Each fixture must assert:

- raw bytes are preserved
- selected decode policy is recorded
- Unicode string is present only when decode is trusted or explicitly overridden
- UI direction can be forced to RTL/LTR without mutating stored value

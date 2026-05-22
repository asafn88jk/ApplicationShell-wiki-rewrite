# Hebrew / Bidi Fixtures

## Hebrew only

שלום

## Hebrew + numbers

שלום 123

## Hebrew + Latin

שלום ABC

## SQL literal

```sql
select * from ASAFN881.CUSTOMERS where NAME_HE = 'שלום 123 ABC';
```

## HTML text node

```html
<p dir="rtl" data-entity-id="person:1">שלום 123 ABC</p>
```

## Required assertions

- Direction controls do not mutate stored string.
- Offset mapping remains stable.
- Bidi isolate decorations do not change document text.
- CCSID 65535 values are not silently decoded.

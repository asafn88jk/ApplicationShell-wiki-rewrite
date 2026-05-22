-- Completion should suggest schemas, relations, aliases, fields, functions, and snippets.
select c.CUSTOMER_ID, c.NAME_HE
from ASAFN881.CUSTOMERS c
where c.NAME_HE = 'שלום 123 ABC';

-- Relationship hint should suggest join to ORDERS by CUSTOMER_ID.
select *
from ASAFN881.CUSTOMERS c
join ASAFN881.ORDERS o on c.CUSTOMER_ID = o.CUSTOMER_ID;

-- Invalid relation should produce backend diagnostic.
select *
from ASAFN881.DOES_NOT_EXIST;

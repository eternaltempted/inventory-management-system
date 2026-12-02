ALTER TYPE public.actor_role RENAME VALUE 'administrator' TO 'ADMINISTRATOR';
ALTER TYPE public.actor_role RENAME VALUE 'manager' TO 'MANAGER';
ALTER TYPE public.actor_role RENAME VALUE 'courier' TO 'COURIER';

ALTER TYPE public.document_status RENAME VALUE 'completed' TO 'COMPLETED';
ALTER TYPE public.document_status RENAME VALUE 'draft' TO 'DRAFT';
ALTER TYPE public.document_status RENAME VALUE 'cancelled' TO 'CANCELLED';

ALTER TYPE public.delivery_status RENAME VALUE 'delivered' TO 'DELIVERED';
ALTER TYPE public.delivery_status RENAME VALUE 'pending' TO 'PENDING';
ALTER TYPE public.delivery_status RENAME VALUE 'not delivered' TO 'NOT_DELIVERED';
ALTER TABLE public.inbound_receipt
ALTER COLUMN delivered_at DROP NOT NULL;

ALTER TABLE public.outbound_delivery
ALTER COLUMN courier_id DROP NOT NULL;
ALTER TABLE public.inbound_receipt_item
DROP CONSTRAINT inbound_receipt_item_inbound_receipt_id_fkey;

ALTER TABLE public.inbound_receipt_item
ADD CONSTRAINT inbound_receipt_item_receipt_fk
FOREIGN KEY (inbound_receipt_id)
REFERENCES public.inbound_receipt(id)
ON DELETE CASCADE;

ALTER TABLE public.outbound_delivery_item
DROP CONSTRAINT outbound_delivery_item_outbound_delivery_id_fkey;

ALTER TABLE public.outbound_delivery_item
ADD CONSTRAINT outbound_delivery_item_delivery_fk
FOREIGN KEY (outbound_delivery_id)
REFERENCES public.outbound_delivery(id)
ON DELETE CASCADE;
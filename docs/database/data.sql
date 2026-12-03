BEGIN;

-- 1. Allow the new material type 'tagplade'
ALTER TABLE public.material DROP CONSTRAINT material_type_check;
ALTER TABLE public.material
    ADD CONSTRAINT material_type_check CHECK (type IN ('stolpe', 'rem', 'spaer', 'stern', 'skrue', 'tagplade'));

-- 2. Remove the old test materials (only safe while order_line is empty)
DELETE FROM public.material_variant;
DELETE FROM public.material;

-- 3. One material for each part of the carport (names from Fog's guide CP01 DUR)
INSERT INTO public.material (name, unit, type) VALUES
    ('97x97 mm trykimp. stolpe', 'stk', 'stolpe'),
    ('45x195 mm spærtræ ubh.', 'stk', 'rem'),
    ('45x195 mm spærtræ ubh.', 'stk', 'spaer'),
    ('25x200 mm trykimp. brædt', 'stk', 'stern'),
    ('Plastmo Ecolite blåtonet', 'stk', 'tagplade');
    ('Plastmo bundskruer 200 stk.', 'pakke', 'skrue');

-- 4. One variant for each material. Prices marked TODO are examples, not Fog's prices.
INSERT INTO public.material_variant (material_id, length, item_number, price) VALUES
    ((SELECT id FROM public.material WHERE type = 'stolpe'), 300, '1001', 189.00),
    ((SELECT id FROM public.material WHERE type = 'rem'), 600, '2001', 390.00),
    ((SELECT id FROM public.material WHERE type = 'spaer'), 600, '3001', 390.00),
    ((SELECT id FROM public.material WHERE type = 'stern'), 540, '4001', 149.00),     -- TODO price
    ((SELECT id FROM public.material WHERE type = 'tagplade'), 600, '5001', 399.00);  -- TODO price
    ((SELECT id FROM public.material WHERE type = 'skrue'), NULL, '6001', 429.00);    -- TODO price

COMMIT;

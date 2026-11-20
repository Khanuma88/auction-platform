INSERT INTO app_user (username, email, password_hash, display_name, role) VALUES
                                                                              ('admin',     'admin@auction.local',     '$2a$10$drw2Ue0P1EpvOo9V3RcfheMoO/wTtZeCzGL9YLvITioJ53k2hY0Ay', 'Admin',          'ADMIN'),
                                                                              ('moderator', 'moderator@auction.local', '$2a$10$drw2Ue0P1EpvOo9V3RcfheMoO/wTtZeCzGL9YLvITioJ53k2hY0Ay', 'Maja Moderator', 'MODERATOR'),
                                                                              ('seller1',   'seller1@auction.local',   '$2a$10$drw2Ue0P1EpvOo9V3RcfheMoO/wTtZeCzGL9YLvITioJ53k2hY0Ay', 'Ivan Horvat',    'SELLER'),
                                                                              ('seller2',   'seller2@auction.local',   '$2a$10$drw2Ue0P1EpvOo9V3RcfheMoO/wTtZeCzGL9YLvITioJ53k2hY0Ay', 'Ana Kovac',      'SELLER'),
                                                                              ('bidder1',   'bidder1@auction.local',   '$2a$10$drw2Ue0P1EpvOo9V3RcfheMoO/wTtZeCzGL9YLvITioJ53k2hY0Ay', 'Marko Babic',    'BIDDER'),
                                                                              ('bidder2',   'bidder2@auction.local',   '$2a$10$drw2Ue0P1EpvOo9V3RcfheMoO/wTtZeCzGL9YLvITioJ53k2hY0Ay', 'Petra Novak',    'BIDDER');

INSERT INTO auction (seller_id, title, description, status, starts_at, ends_at, original_ends_at, closed_at) VALUES
                                                                                                                 ((SELECT id FROM app_user WHERE username = 'seller1'),
                                                                                                                  'Vintage cameras and lenses', 'Film cameras from the 1970s and 1980s, all tested.',
                                                                                                                  'OPEN', now() - interval '2 days', now() + interval '5 days', now() + interval '5 days', NULL),
                                                                                                                 ((SELECT id FROM app_user WHERE username = 'seller2'),
                                                                                                                  'Contemporary art prints', 'Signed limited-edition prints by local artists.',
                                                                                                                  'SCHEDULED', now() + interval '3 days', now() + interval '10 days', now() + interval '10 days', NULL),
                                                                                                                 ((SELECT id FROM app_user WHERE username = 'seller1'),
                                                                                                                  'Rare books clearance', 'First editions and antique atlases.',
                                                                                                                  'CLOSED', now() - interval '20 days', now() - interval '10 days', now() - interval '10 days', now() - interval '10 days');

INSERT INTO lot (auction_id, category_id, title, seller_notes, description, starting_price, min_increment, status) VALUES
                                                                                                                       ((SELECT id FROM auction WHERE title = 'Vintage cameras and lenses'), (SELECT id FROM category WHERE name = 'Electronics'),
                                                                                                                        'Canon AE-1 with 50mm f/1.8', 'works, light meter ok, small scratch on top plate',
                                                                                                                        'Classic 35mm SLR in working condition. Light meter tested. Minor scratch on the top plate.', 80.00, 5.00, 'APPROVED'),
                                                                                                                       ((SELECT id FROM auction WHERE title = 'Vintage cameras and lenses'), (SELECT id FROM category WHERE name = 'Electronics'),
                                                                                                                        'Olympus OM-1 body', 'body only, new light seals',
                                                                                                                        'Mechanical SLR body with freshly replaced light seals.', 60.00, 5.00, 'APPROVED'),
                                                                                                                       ((SELECT id FROM auction WHERE title = 'Vintage cameras and lenses'), (SELECT id FROM category WHERE name = 'Collectibles'),
                                                                                                                        'Leica-style replica rangefinder', 'looks like a leica, has red dot logo',
                                                                                                                        NULL, 40.00, 2.00, 'PENDING_MODERATION'),
                                                                                                                       ((SELECT id FROM auction WHERE title = 'Contemporary art prints'), (SELECT id FROM category WHERE name = 'Art'),
                                                                                                                        'Adriatic coast, screen print 3/50', 'signed, 50x70 cm, unframed',
                                                                                                                        'Signed screen print, edition 3 of 50, 50 x 70 cm, unframed.', 120.00, 10.00, 'APPROVED'),
                                                                                                                       ((SELECT id FROM auction WHERE title = 'Rare books clearance'), (SELECT id FROM category WHERE name = 'Books'),
                                                                                                                        'Atlas of Europe, 1898', 'some foxing, binding solid',
                                                                                                                        'Antique atlas from 1898. Some foxing on the pages, binding is solid.', 200.00, 10.00, 'SOLD');

INSERT INTO bid (lot_id, bidder_id, amount, kind, status, placed_at) VALUES
                                                                         ((SELECT id FROM lot WHERE title = 'Canon AE-1 with 50mm f/1.8'), (SELECT id FROM app_user WHERE username = 'bidder1'), 85.00, 'MANUAL', 'ACCEPTED', now() - interval '30 hours'),
                                                                         ((SELECT id FROM lot WHERE title = 'Canon AE-1 with 50mm f/1.8'), (SELECT id FROM app_user WHERE username = 'bidder2'), 90.00, 'MANUAL', 'ACCEPTED', now() - interval '20 hours'),
                                                                         ((SELECT id FROM lot WHERE title = 'Canon AE-1 with 50mm f/1.8'), (SELECT id FROM app_user WHERE username = 'bidder1'), 95.00, 'PROXY',  'ACCEPTED', now() - interval '20 hours'),
                                                                         ((SELECT id FROM lot WHERE title = 'Atlas of Europe, 1898'),      (SELECT id FROM app_user WHERE username = 'bidder2'), 210.00, 'MANUAL', 'ACCEPTED', now() - interval '12 days');

UPDATE lot l
SET current_price  = b.amount,
    leading_bid_id = b.id
    FROM (SELECT DISTINCT ON (lot_id) id, lot_id, amount
      FROM bid
      WHERE status = 'ACCEPTED'
      ORDER BY lot_id, amount DESC) b
WHERE l.id = b.lot_id;

INSERT INTO proxy_bid (lot_id, bidder_id, max_amount) VALUES
    ((SELECT id FROM lot WHERE title = 'Canon AE-1 with 50mm f/1.8'), (SELECT id FROM app_user WHERE username = 'bidder1'), 150.00);

INSERT INTO moderation_case (lot_id, flag_reason, ai_suggested_category, ai_confidence) VALUES
    ((SELECT id FROM lot WHERE title = 'Leica-style replica rangefinder'),
     'Possible counterfeit: mentions a brand logo on a replica', 'Counterfeit goods', 0.820);
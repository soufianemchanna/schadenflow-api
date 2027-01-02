CREATE TABLE holidays
(
    holiday_date DATE         NOT NULL,
    name         VARCHAR(100) NOT NULL,
    CONSTRAINT pk_holidays PRIMARY KEY (holiday_date)
);

-- Portugal national public holidays - 2027

INSERT INTO holidays (holiday_date, name)
VALUES
    ('2027-01-01', 'Ano Novo'),
    ('2027-03-26', 'Sexta-feira Santa'),
    ('2027-03-28', 'Domingo de Páscoa'),
    ('2027-04-25', 'Dia da Liberdade'),
    ('2027-05-01', 'Dia do Trabalhador'),
    ('2027-05-27', 'Corpo de Deus'),
    ('2027-06-10', 'Dia de Portugal'),
    ('2027-08-15', 'Assunção de Nossa Senhora'),
    ('2027-10-05', 'Implantação da República'),
    ('2027-11-01', 'Dia de Todos os Santos'),
    ('2027-12-01', 'Restauração da Independência'),
    ('2027-12-08', 'Imaculada Conceição'),
    ('2027-12-25', 'Natal');
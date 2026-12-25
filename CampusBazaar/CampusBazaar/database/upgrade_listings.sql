-- Run once on the original CampusBazaarDB schema, before the listings update.
-- Back up the database first. Do not run this on a fresh or already upgraded schema.

CREATE TABLE ItemType (
    typeID INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    typeName VARCHAR(50) NOT NULL,
    CONSTRAINT PK_ItemType PRIMARY KEY (typeID),
    CONSTRAINT UQ_ItemType_Name UNIQUE (typeName)
);

CREATE TABLE SubjectCategory (
    subjectID INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    subjectName VARCHAR(80) NOT NULL,
    typeID INTEGER,
    CONSTRAINT PK_SubjectCategory PRIMARY KEY (subjectID),
    CONSTRAINT UQ_SubjectCategory_Name UNIQUE (subjectName),
    CONSTRAINT FK_Subject_Type FOREIGN KEY (typeID) REFERENCES ItemType(typeID)
);

ALTER TABLE PrelovedItem ADD COLUMN typeID INTEGER;
ALTER TABLE PrelovedItem ADD COLUMN subjectID INTEGER;
ALTER TABLE PrelovedItem ADD COLUMN quantityAvailable INTEGER NOT NULL DEFAULT 1;
ALTER TABLE PrelovedItem ADD COLUMN soldCount INTEGER NOT NULL DEFAULT 0;
ALTER TABLE PrelovedItem ADD COLUMN coverBg VARCHAR(20);
ALTER TABLE PrelovedItem ADD COLUMN coverFg VARCHAR(20);
ALTER TABLE PrelovedItem ADD COLUMN hasPhoto SMALLINT NOT NULL DEFAULT 1;

ALTER TABLE PrelovedItem ADD CONSTRAINT FK_Item_Type
    FOREIGN KEY (typeID) REFERENCES ItemType(typeID);
ALTER TABLE PrelovedItem ADD CONSTRAINT FK_Item_Subject
    FOREIGN KEY (subjectID) REFERENCES SubjectCategory(subjectID);

CREATE INDEX IDX_Item_Type ON PrelovedItem(typeID);
CREATE INDEX IDX_Item_Subject ON PrelovedItem(subjectID);

-- Default lookup seed data for ItemType and SubjectCategory
INSERT INTO ItemType (typeName) VALUES ('Textbooks');
INSERT INTO ItemType (typeName) VALUES ('Equipment');
INSERT INTO ItemType (typeName) VALUES ('Others');

INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Engineering', (SELECT typeID FROM ItemType WHERE typeName = 'Textbooks'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Science', (SELECT typeID FROM ItemType WHERE typeName = 'Textbooks'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Business', (SELECT typeID FROM ItemType WHERE typeName = 'Textbooks'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Medicine', (SELECT typeID FROM ItemType WHERE typeName = 'Textbooks'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Arts and Languages', (SELECT typeID FROM ItemType WHERE typeName = 'Textbooks'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('IT', (SELECT typeID FROM ItemType WHERE typeName = 'Others'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Lab', (SELECT typeID FROM ItemType WHERE typeName = 'Equipment'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Art and Design', (SELECT typeID FROM ItemType WHERE typeName = 'Equipment'));
INSERT INTO SubjectCategory (subjectName, typeID)
    VALUES ('Calculators', (SELECT typeID FROM ItemType WHERE typeName = 'Equipment'));

-- Keep the original category text. Unknown categories leave both IDs null.
UPDATE PrelovedItem SET subjectID = (
    SELECT subjectID FROM SubjectCategory
    WHERE LOWER(subjectName) = LOWER(TRIM(PrelovedItem.category))
);

UPDATE PrelovedItem SET typeID = (
    SELECT typeID FROM SubjectCategory
    WHERE subjectID = PrelovedItem.subjectID
) WHERE subjectID IS NOT NULL;

UPDATE PrelovedItem SET typeID = (
    SELECT typeID FROM ItemType
    WHERE LOWER(typeName) = LOWER(TRIM(PrelovedItem.category))
) WHERE subjectID IS NULL;

UPDATE PrelovedItem SET quantityAvailable = 0 WHERE UPPER(TRIM(status)) <> 'AVAILABLE';

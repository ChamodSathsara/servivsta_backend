alter table breakdown
    add column contact_person_name varchar(150) null after contact_email,
    add column contact_mobile_number varchar(30) null after contact_person_name;

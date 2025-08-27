-- auto-generated definition
create table t_closure_table
(
    id            bigint auto_increment
        primary key,
    ancestor      bigint      not null,
    descendant    bigint      not null,
    distance      int         not null,
    creator       varchar(32) not null,
    creator_name  varchar(32) not null,
    create_time   datetime(3) not null,
    modifier      varchar(32) not null,
    modifier_name varchar(32) not null,
    modify_time   datetime(3) not null
);

create index t_closure_table_down
    on t_closure_table (ancestor, descendant, distance);

create index t_closure_table_up
    on t_closure_table (descendant, ancestor, distance);

delete from t_closure_table;
package logicole.servers.search.filter;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class Example {
    public Long id;
    public String firstName;
    public String lastName;
    public String comment;
    public String userId;

    @LcJsonFormatDate
    public Date created = new Date();
}
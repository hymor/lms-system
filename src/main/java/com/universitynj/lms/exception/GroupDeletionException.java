package com.universitynj.lms.exception;

public class GroupDeletionException extends RuntimeException {
    public GroupDeletionException(Long groupId) {
        super("Cannot delete group with id " + groupId
                + ": some students would be left without a group");
    }
}

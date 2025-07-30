package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.User;

import java.util.List;

public interface ModeratorRepository {
    List<User> getAllUsers() throws Exception;
}

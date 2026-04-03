package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.income.IncomeRequest;
import com.example.FinAdvisor.dto.income.IncomeResponse;
import com.example.FinAdvisor.entity.Income;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.exception.ResourceNotFoundException;
import com.example.FinAdvisor.exception.UnauthorizedException;
import com.example.FinAdvisor.exception.UserNotFoundException;
import com.example.FinAdvisor.repository.IncomeRepository;
import com.example.FinAdvisor.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class IncomeService {

    private final IncomeRepository repo;
    private final UserRepository userRepo;

    public IncomeService(IncomeRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public IncomeResponse addIncome(String email, IncomeRequest request) {

        User user=userRepo.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));


        Income income = new Income();
        income.setSource(request.getSource());
        income.setAmount(request.getAmount());
        income.setDate(request.getDate());
        income.setUser(user);
        return mapToDTO(repo.save(income));
    }

    public List<IncomeResponse> getIncomes(String email) {
        return repo.findByUserEmail(email)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public IncomeResponse updateIncome(Long id,String email, IncomeRequest request) {
        Income income = repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Income not found with id: " + id));

        if (!income.getUser().getEmail().equals(email)) {
            throw new UnauthorizedException("You are not allowed to delete this income");
        }
        income.setSource(request.getSource());
        income.setAmount(request.getAmount());
        income.setDate(request.getDate());

        return mapToDTO(repo.save(income));
    }

    public void deleteIncome(Long id, String email) {

        Income income = repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Income not found with id: " + id)
                );

        if (!income.getUser().getEmail().equals(email)) {
            throw new UnauthorizedException("You are not allowed to delete this income");
        }

        repo.delete(income);
    }


    public List<IncomeResponse> getIncomesByDate(String email, LocalDate start, LocalDate end) {

        return repo.findByUserEmailAndDateBetween(email, start, end)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    private IncomeResponse mapToDTO(Income income) {
        IncomeResponse dto = new IncomeResponse();
        dto.setId(income.getId());
        dto.setSource(income.getSource());
        dto.setAmount(income.getAmount());
        dto.setDate(income.getDate());
        return dto;
    }
}

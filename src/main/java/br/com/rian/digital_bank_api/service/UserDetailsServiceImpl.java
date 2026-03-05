package br.com.rian.digital_bank_api.service;

import br.com.rian.digital_bank_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        var user = repository.findUserByUsername(username);

        if(user == null){
            throw new UsernameNotFoundException("Usuário não encontrado: " + username);
        }

        return user;
    }
}
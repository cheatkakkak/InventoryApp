package com.example.inventoryapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.inventoryapp.model.User;
import com.example.inventoryapp.repository.UserRepository;

public class LoginViewModel extends AndroidViewModel {
    private UserRepository repository;
    private MutableLiveData<Boolean> loginResult = new MutableLiveData<>();
    private MutableLiveData<User> currentUser = new MutableLiveData<>();

    public LoginViewModel(Application application) {
        super(application);
        repository = new UserRepository(application);
        repository.open();
    }

    public LiveData<Boolean> getLoginResult() {
        return loginResult;
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public void login(String username, String password) {
        new Thread(() -> {
            boolean success = repository.authenticate(username, password);
            loginResult.postValue(success);

            if (success) {
                User user = repository.getUserByUsername(username);
                currentUser.postValue(user);
            }
        }).start();
    }

    public void register(User user) {
        new Thread(() -> {
            if (!repository.doesUsernameExist(user.getUsername())) {
                long id = repository.addUser(user);
                if (id > 0) {
                    user.setId((int) id);
                    currentUser.postValue(user);
                    loginResult.postValue(true);
                } else {
                    loginResult.postValue(false);
                }
            } else {
                loginResult.postValue(false);
            }
        }).start();
    }

    public boolean validateCredentials(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        return username.length() >= 3 && password.length() >= 6;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.close();
    }
}

package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.user.User;
import cz.mendelu.ea.domain.user.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DataImporter {

    private final UserService userService;
    private final ResourceLoader resourceLoader;

    public DataImporter(UserService userService, ResourceLoader resourceLoader) {
        this.userService = userService;
        this.resourceLoader = resourceLoader;
    }

    // @PostConstruct
    @Transactional
    public void importUsers() {
        // get data from 'resources' folder
        Resource resource = resourceLoader.getResource("classpath:data/users.csv");

        // create Users from data
        List<User> userList = parseUsers(resource);

        // save to db
        userService.saveMany(userList);
    }

    public List<User> parseUsers(Resource resource) {
        List<User> userList = new ArrayList<>();
        try {
            CSVReader reader = new CSVReader(new FileReader(resource.getFile()));

            // skip the header row
            reader.skip(1);

            // read row by row
            String[] nextLine;
            while ((nextLine = reader.readNext()) != null) {
                String name = nextLine[0];
                String username = nextLine[1];

                if (!name.isEmpty() && username.length() > 2) {
                    User newUser = new User();
                    newUser.setName(name);
                    newUser.setUsername(username);
                    userList.add(newUser);
                }
            }
            log.info("Loaded {} users successfully.", userList.size());

        } catch (Exception e) {
            log.error("Error parsing CSV file", e);
        }
        return userList;
    }
}

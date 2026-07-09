package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api.AvailableImageFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.ImageStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/images")
class AvailableImageFacadeImpl implements AvailableImageFacade {
    private final ImageStoreService imageStoreService;

    @Autowired
    public AvailableImageFacadeImpl(ImageStoreService imageStoreService) {
        this.imageStoreService = imageStoreService;
    }

    @GetMapping
    public List<String> getAvailableImageNames(){
        return imageStoreService.getImages().parallelStream().map(Image::getName).toList();
    }

    @GetMapping(
            value = "/{imageName}",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public @ResponseBody byte[] getImage(@PathVariable String imageName){
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BufferedImage img = imageStoreService.loadImage(imageName);
            ImageIO.write(img, "png", outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new ImageNotAvailableException(imageName);
        }
    }


    //TODO: remove
    @GetMapping(path = "/bettername2", produces = MediaType.IMAGE_PNG_VALUE)
    public @ResponseBody byte[] getImageBetterName() throws IOException {
        return getImageFromIDArray(new long[][]{{}});
    }

    //TODO: remove
    @Override
    @GetMapping(path = "/bettername", produces = MediaType.IMAGE_PNG_VALUE)
    public @ResponseBody byte[] getImageFromIDArray(@RequestBody long[][] ids) throws IOException {
        ids = removeFunction("test.txt");
        long[][] resolvedIds = imageStoreService.resolveIDs(ids);
        BufferedImage img = imageStoreService.getImageFromIDArray(resolvedIds);

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(img, "png", outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error(e.getMessage());
            return null;
        }
    }

    //TODO remove
    private long[][] removeFunction(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            List<List<Long>> ids = new ArrayList<>();
            br.lines().forEach(line -> {
                ids.add(new ArrayList<>());
                for (String s : line.split(",")) {
                    ids.getLast().add(Long.parseLong(s));
                }
            });
            long[][] out = new long[ids.size()][ids.getFirst().size()];
            for (int i = 0; i < ids.size(); i++) {
                for (int j = 0; j < ids.getFirst().size(); j++) {
                    out[i][j] = ids.get(i).get(j);
                }
            }
            return out;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @ExceptionHandler(ImageNotAvailableException.class)
    public boolean handleImageNotAvailableException(ImageNotAvailableException e) {
        log.warn(e.getMessage());
        return false;
    }
}

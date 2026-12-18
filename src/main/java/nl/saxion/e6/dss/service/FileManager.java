package nl.saxion.e6.dss.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import nl.saxion.e6.dss.domain.FileDescriptor;
import nl.saxion.e6.dss.exceptions.BusinessException;
import nl.saxion.e6.dss.exceptions.NotFoundException;
import nl.saxion.e6.dss.exceptions.SystemException;
import nl.saxion.e6.dss.repository.FileDescriptorDao;
import nl.saxion.e6.dss.utils.ExceptionUtil;
import org.apache.commons.codec.binary.Hex;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serial;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

/**
 * Application-scoped service for managing the local storage.
 *
 * @author Jaap Reitsma
 *
 */
@ApplicationScoped
@Transactional(rollbackOn = {BusinessException.class, IOException.class})
//@Logging
public class FileManager implements Serializable {
    @Serial
    private static final long serialVersionUID = -3160993096687246235L;

    @Inject
    private Logger logger;

    // Root of the file library
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.fileStorageRoot")
    private String fileLibraryRoot;

    @Inject
    private FileDescriptorDao fileDescriptorDao;

    protected Path getPath(FileDescriptor aFile) {
        return Paths.get(fileLibraryRoot).resolve(aFile.getFilePath());
    }

    public FileDescriptor create(FileDescriptor aFile) throws IOException {
        Path p = getPath(aFile);
        Files.createDirectories(p.getParent());
        // When a file is created, the initial size is 0.
        byte[] bytes = aFile.getData() == null ? new byte[0] : aFile.getData();
        updateFileData(null, aFile, new ByteArrayInputStream(bytes));
        FileDescriptor fddb = null;
        try {
            fddb = fileDescriptorDao.save(aFile);
        } catch (Exception ex) {
            Files.deleteIfExists(p);
            throw ex;
        }
        return fddb;
    }

    protected void updateFileData(Path oldTarget, FileDescriptor aFile, InputStream inputStream) throws IOException {
        try (inputStream) {
            MessageDigest sd = MessageDigest.getInstance("MD5");
            DigestInputStream dis = new DigestInputStream(inputStream, sd);
            Path target = getPath(aFile);
            Files.createDirectories(target.getParent());
            if (oldTarget != null && !oldTarget.getFileName().equals(target.getFileName()) && Files.isReadable(oldTarget)) {
                Files.move(oldTarget, target, StandardCopyOption.REPLACE_EXISTING);
            }
            long count = Files.copy(dis, target, StandardCopyOption.REPLACE_EXISTING);
            aFile.setFileSize(Math.toIntExact(count));
            byte[] theDigest = sd.digest();
            aFile.setChecksum(Hex.encodeHexString(theDigest));

            // In case of an image: Determine the dimensions
            BufferedImage bimg = null;
            if (aFile.getMimeType() != null && aFile.getMimeType().startsWith("image") && count > 0) {
                try {
                    bimg = ImageIO.read(getPath(aFile).toFile());
                } catch (Exception ex) {
                    logger.error("Error creating BufferedImage for {} - {}", aFile.getFilePath().toString(), String.join("\n\t", ExceptionUtil.unwindException(ex)));
                }
            }
            if (bimg != null) {
                aFile.setWidth(bimg.getWidth());
                aFile.setHeight(bimg.getHeight());
            } else {
                aFile.setWidth(null);
                aFile.setHeight(null);
            }
        } catch (NoSuchAlgorithmException e) {
            throw new SystemException("No MD5 algorithm! - ", e);
        }
    }

    public FileDescriptor update(FileDescriptor aFile) throws NotFoundException {
        FileDescriptor fddb = fileDescriptorDao.find(aFile.getId()).orElseThrow(() -> new NotFoundException("File not found: " + aFile.getId()));
        // The only attributes not depending on the content.
        fddb.setTitle(aFile.getTitle());
        fddb.setTempFile(aFile.isTempFile());
        return fddb;
    }

    public FileDescriptor update(FileDescriptor aFile, InputStream dataStream) throws IOException, NotFoundException {
        FileDescriptor fddb = fileDescriptorDao.find(aFile.getId()).orElseThrow(() -> new NotFoundException("File not found: " + aFile.getId()));
        Path pdb = getPath(fddb);
        fileDescriptorDao.detach(fddb);
        fddb = null;
        updateFileData(pdb, aFile, dataStream);
        fddb = fileDescriptorDao.merge(aFile);
        return fddb;
    }

    public void delete(FileDescriptor aFile) throws IOException {
        Optional<FileDescriptor> ofddb = fileDescriptorDao.find(aFile.getId());
        if (ofddb.isPresent()) {
            FileDescriptor fddb = ofddb.get();
            Path p = getPath(fddb);
            Files.deleteIfExists(p);
            fileDescriptorDao.remove(fddb);
        }
    }

    public Optional<FileDescriptor> load(FileDescriptor aFile) {
        return fileDescriptorDao.find(aFile.getId());
    }

    public FileDescriptor findByFilename(String filename) {
        return fileDescriptorDao.findByFilename(filename);
    }

    public String getContentAsString(FileDescriptor aFile) throws IOException {
        String charset = aFile.getCharset() != null ? aFile.getCharset() : "UTF-8";
        return new String(getContent(aFile), charset);
    }

    public byte[] getContent(FileDescriptor aFile) throws IOException {
        return Files.readAllBytes(getPath(aFile));
    }

    void setFileLibraryRoot(String fileLibraryRoot) {
        this.fileLibraryRoot = fileLibraryRoot;
    }

    void setFileDescriptorDao(FileDescriptorDao fileDescriptorDao) {
        this.fileDescriptorDao = fileDescriptorDao;
    }

    void setLogger(Logger logger) {
        this.logger = logger;
    }

    /**
     * Remove temporary files older than 24 hours.
     */
    public void removeTemporaryFiles() {
        try {
            var fileIds = fileDescriptorDao.listTempFilesCreatedMoreThanHoursAgo(24);
            for (var fid : fileIds) {
                delete(fileDescriptorDao.getReference(fid));
            }
        } catch (Exception ex) {
            logger.error("Error removing temporary files", ex);
        }
    }
}

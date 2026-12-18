package nl.saxion.e6.dss.service;

import nl.saxion.e6.dss.domain.FileDescriptor;
import nl.saxion.e6.dss.exceptions.NotFoundException;
import nl.saxion.e6.dss.repository.FileDescriptorDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileManagerTest {

    @Mock
    private FileDescriptorDao fileDescriptorDao;

    @Mock
    private Logger logger;

    @InjectMocks
    private FileManager fileManager;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileManager.setFileLibraryRoot(tempDir.toString());
        fileManager.setFileDescriptorDao(fileDescriptorDao);
        fileManager.setLogger(logger);
    }

    @Test
    @DisplayName("create should write file to disk, compute MD5 checksum, and persist entity")
    void testCreate_Success() throws IOException {
        FileDescriptor fd = FileDescriptor.newFile("text/plain", "UTF-8");
        fd.setData("Hello World".getBytes(StandardCharsets.UTF_8));

        when(fileDescriptorDao.save(fd)).thenReturn(fd);

        FileDescriptor result = fileManager.create(fd);

        assertNotNull(result);
        assertEquals(11, result.getFileSize());
        assertNotNull(result.getChecksum());

        Path expectedPath = tempDir.resolve(fd.getFilePath());
        assertTrue(Files.exists(expectedPath));
        assertEquals("Hello World", Files.readString(expectedPath));
        verify(fileDescriptorDao).save(fd);
    }

    @Test
    @DisplayName("create should delete file from disk and propagate exception if DB save fails")
    void testCreate_DbFailureCleansUpFile() {
        FileDescriptor fd = FileDescriptor.newFile("text/plain", "UTF-8");
        fd.setData("temporary data".getBytes(StandardCharsets.UTF_8));

        when(fileDescriptorDao.save(fd)).thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () -> fileManager.create(fd));

        Path expectedPath = tempDir.resolve(fd.getFilePath());
        assertFalse(Files.exists(expectedPath));
    }

    @Test
    @DisplayName("update should update title and temp status of existing file")
    void testUpdate_Success() throws NotFoundException {
        FileDescriptor existing = FileDescriptor.newTempFile("text/plain", "UTF-8");
        existing.setId(10L);
        existing.setTitle("Old Title");

        when(fileDescriptorDao.find(10L)).thenReturn(Optional.of(existing));

        FileDescriptor updated = new FileDescriptor();
        updated.setId(10L);
        updated.setTitle("New Title");
        updated.setTempFile(false);

        FileDescriptor result = fileManager.update(updated);

        assertEquals("New Title", result.getTitle());
        assertFalse(result.isTempFile());
        verify(fileDescriptorDao).find(10L);
    }

    @Test
    @DisplayName("update should throw NotFoundException when file does not exist in DB")
    void testUpdate_NotFound() {
        FileDescriptor fd = new FileDescriptor();
        fd.setId(999L);

        when(fileDescriptorDao.find(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> fileManager.update(fd));
    }

    @Test
    @DisplayName("update with dataStream should replace existing file data on disk and merge")
    void testUpdateWithDataStream_Success() throws IOException, NotFoundException {
        FileDescriptor existing = FileDescriptor.newFile("text/plain", "UTF-8");
        existing.setId(5L);

        Path existingFile = tempDir.resolve(existing.getFilePath());
        Files.createDirectories(existingFile.getParent());
        Files.writeString(existingFile, "old content");

        when(fileDescriptorDao.find(5L)).thenReturn(Optional.of(existing));

        FileDescriptor updateTarget = FileDescriptor.newFile("text/plain", "UTF-8");
        updateTarget.setId(5L);

        Path updateTargetFile = tempDir.resolve(updateTarget.getFilePath());
        when(fileDescriptorDao.merge(updateTarget)).thenReturn(updateTarget);

        ByteArrayInputStream newContent = new ByteArrayInputStream("brand new content".getBytes(StandardCharsets.UTF_8));
        FileDescriptor result = fileManager.update(updateTarget, newContent);

        assertNotNull(result);
        assertTrue(Files.exists(updateTargetFile));
        assertEquals("brand new content", Files.readString(updateTargetFile));
        verify(fileDescriptorDao).detach(existing);
        verify(fileDescriptorDao).merge(updateTarget);
    }

    @Test
    @DisplayName("delete should remove file from disk and delete entity from DB")
    void testDelete_Success() throws IOException {
        FileDescriptor fd = FileDescriptor.newFile("text/plain", "UTF-8");
        fd.setId(15L);

        Path targetFile = tempDir.resolve(fd.getFilePath());
        Files.createDirectories(targetFile.getParent());
        Files.writeString(targetFile, "content to remove");

        when(fileDescriptorDao.find(15L)).thenReturn(Optional.of(fd));

        fileManager.delete(fd);

        assertFalse(Files.exists(targetFile));
        verify(fileDescriptorDao).remove(fd);
    }

    @Test
    @DisplayName("delete should do nothing if entity is not found in DB")
    void testDelete_EntityNotFound() throws IOException {
        FileDescriptor fd = new FileDescriptor();
        fd.setId(999L);

        when(fileDescriptorDao.find(999L)).thenReturn(Optional.empty());

        fileManager.delete(fd);

        verify(fileDescriptorDao, never()).remove(any());
    }

    @Test
    @DisplayName("getContent and getContentAsString should read bytes and characters from disk")
    void testGetContent() throws IOException {
        FileDescriptor fd = FileDescriptor.newFile("text/plain", "UTF-8");

        Path file = tempDir.resolve(fd.getFilePath());
        Files.createDirectories(file.getParent());
        Files.writeString(file, "Sample text");

        byte[] bytes = fileManager.getContent(fd);
        assertArrayEquals("Sample text".getBytes(StandardCharsets.UTF_8), bytes);

        String text = fileManager.getContentAsString(fd);
        assertEquals("Sample text", text);
    }

    @Test
    @DisplayName("removeTemporaryFiles should query old temp files and invoke delete")
    void testRemoveTemporaryFiles() throws IOException {
        when(fileDescriptorDao.listTempFilesCreatedMoreThanHoursAgo(24)).thenReturn(List.of(101L, 102L));

        FileDescriptor fd1 = FileDescriptor.newTempFile("text/plain", "UTF-8");
        fd1.setId(101L);

        FileDescriptor fd2 = FileDescriptor.newTempFile("text/plain", "UTF-8");
        fd2.setId(102L);

        Path p1 = tempDir.resolve(fd1.getFilePath());
        Path p2 = tempDir.resolve(fd2.getFilePath());
        Files.createDirectories(p1.getParent());
        Files.createDirectories(p2.getParent());
        Files.writeString(p1, "t1");
        Files.writeString(p2, "t2");

        when(fileDescriptorDao.getReference(101L)).thenReturn(fd1);
        when(fileDescriptorDao.getReference(102L)).thenReturn(fd2);
        when(fileDescriptorDao.find(101L)).thenReturn(Optional.of(fd1));
        when(fileDescriptorDao.find(102L)).thenReturn(Optional.of(fd2));

        fileManager.removeTemporaryFiles();

        verify(fileDescriptorDao).remove(fd1);
        verify(fileDescriptorDao).remove(fd2);
        assertFalse(Files.exists(p1));
        assertFalse(Files.exists(p2));
    }
}

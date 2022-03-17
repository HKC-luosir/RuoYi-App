package com.ruoyi.project.cms.lucene;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.html.HtmlStrUtil;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.search.highlight.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Paths;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * lucene 全文索引类
 */
@Component
public class ArticleIndex {

    private Logger logger = LoggerFactory.getLogger(ArticleIndex.class);

    private Directory dir=null;

    @Value("${lucene.index-path}")
    private String lucenePath;

    /**
     * 获取IndexWriter实例
     * @return
     * @throws Exception
     */
    private IndexWriter getWriter()throws Exception{
        dir= FSDirectory.open(Paths.get(lucenePath));
        SmartChineseAnalyzer analyzer=new SmartChineseAnalyzer();
        IndexWriterConfig iwc=new IndexWriterConfig(analyzer);
        IndexWriter writer=new IndexWriter(dir, iwc);
        return writer;
    }

    /**
     * 添加帖子索引
     * @param
     */
    public synchronized void addIndex(ProjectSource projectSource){
        IndexWriter writer = null;
        try{
            writer=getWriter();
            Document doc=new Document();
            doc.add(new StringField("id",String.valueOf(projectSource.getId()), Field.Store.YES));
            doc.add(new TextField("name",projectSource.getTitle(),Field.Store.YES));
            doc.add(new StringField("publishDate", DateUtils.parseDateToStr("yyyy-MM-dd",new Date()),Field.Store.YES));
            doc.add(new TextField("content",projectSource.getFuctionContent(),Field.Store.YES));
            writer.addDocument(doc);

        }catch(Exception e){
            logger.error("add article index error :",e);
        }finally{
            if (writer != null){
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error("write close error :",e);
                }
            }
        }
    }

    public synchronized void addIndexAll(List<ProjectSource> list){
        IndexWriter writer = null;
        try{
            writer=getWriter();
            for (ProjectSource projectSource : list) {
                Document doc=new Document();
                doc.add(new StringField("id",String.valueOf(projectSource.getId()), Field.Store.YES));
                doc.add(new TextField("name",projectSource.getTitle(),Field.Store.YES));
                doc.add(new StringField("publishDate", DateUtils.parseDateToStr("yyyy-MM-dd",new Date()),Field.Store.YES));
                doc.add(new TextField("content",projectSource.getFuctionContent(),Field.Store.YES));
                if (StringUtils.isNotEmpty(projectSource.getProjectLable())) {
                    doc.add(new StringField("projectLable", projectSource.getProjectLable(), Field.Store.YES));
                }
                doc.add(new StringField("isCheck",projectSource.getIsCheck(), Field.Store.YES));
                doc.add(new StringField("isRecommend",projectSource.getIsRecommend(), Field.Store.YES));
                writer.addDocument(doc);
            }
            logger.info("create all article index success");
        }catch(Exception e){
            logger.error("create all article index error :",e);
        }finally{
            if (writer != null){
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error("write close error :",e);
                }
            }
        }
    }

    /**
     * 更新帖子索引
     * @param projectSource
     * @throws Exception
     */
    public synchronized void updateIndex(ProjectSource projectSource){
        IndexWriter writer = null;
        try{
            writer = getWriter();
            Document doc=new Document();
            doc.add(new StringField("id",String.valueOf(projectSource.getId()),Field.Store.YES));
            doc.add(new TextField("name",projectSource.getTitle(),Field.Store.YES));
            doc.add(new StringField("publishDate", DateUtils.parseDateToStr( "yyyy-MM-dd",new Date()),Field.Store.YES));
            doc.add(new TextField("content",projectSource.getFuctionContent(),Field.Store.YES));
            if (StringUtils.isNotEmpty(projectSource.getProjectLable())) {
                doc.add(new StringField("projectLable", projectSource.getProjectLable(), Field.Store.YES));
            }
            doc.add(new StringField("isCheck",projectSource.getIsCheck(), Field.Store.YES));
            doc.add(new StringField("isRecommend",projectSource.getIsRecommend(), Field.Store.YES));
            writer.updateDocument(new Term("id", String.valueOf(projectSource.getId())), doc);
        }catch(Exception e){
            logger.error("update all article index error :",e);
        }finally{
            if (writer != null){
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error("write close error :",e);
                }
            }
        }
    }

    /**
     * 删除帖子索引
     * @param id
     * @throws Exception
     */
    public synchronized void deleteIndex(String id){
        IndexWriter writer = null;
        try{
            writer=getWriter();
            writer.deleteDocuments(new Term("id",id));
            writer.forceMergeDeletes(); // 强制删除
            writer.commit();
        }catch(Exception e){
            logger.error("delete all article index error :",e);
        }finally{
            if (writer != null){
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error("write close error :",e);
                }
            }
        }
    }

    /**
     * 查询帖子信息五高亮
     * @param q 查询关键字
     * @return
     * @throws Exception
     */
    public List<ProjectSource> searchNoHighLighter(String q)throws Exception{
        dir=FSDirectory.open(Paths.get(lucenePath));
        IndexReader reader = DirectoryReader.open(dir);
        IndexSearcher is=new IndexSearcher(reader);
        BooleanQuery.Builder booleanQuery = new BooleanQuery.Builder();
        SmartChineseAnalyzer analyzer=new SmartChineseAnalyzer();
        QueryParser parser=new QueryParser("name",analyzer);
        Query query=parser.parse(q);
        QueryParser parser2=new QueryParser("content",analyzer);
        Query query2=parser2.parse(q);
        booleanQuery.add(query, BooleanClause.Occur.SHOULD);
        booleanQuery.add(query2,BooleanClause.Occur.SHOULD);
        TopDocs hits=is.search(booleanQuery.build(), 100);
        List<ProjectSource> articleList=new LinkedList<ProjectSource>();
        for(ScoreDoc scoreDoc:hits.scoreDocs){
            Document doc=is.doc(scoreDoc.doc);
            ProjectSource projectSource=new ProjectSource();
            projectSource.setId(doc.get("id").toString());
            String name=doc.get("name");
            projectSource.setTitle(name);
            articleList.add(projectSource);
        }
        return articleList;
    }

    /**
     * 查询帖子信息
     * @param q 查询关键字
     * @return
     * @throws Exception
     */
    public List<ProjectSource> search(String q)throws Exception{
        dir=FSDirectory.open(Paths.get(lucenePath));
        IndexReader reader = DirectoryReader.open(dir);
        IndexSearcher is=new IndexSearcher(reader);
        BooleanQuery.Builder booleanQuery = new BooleanQuery.Builder();
        SmartChineseAnalyzer analyzer=new SmartChineseAnalyzer();
        QueryParser parser=new QueryParser("name",analyzer);
        Query query=parser.parse(q);
        QueryParser parser2=new QueryParser("content",analyzer);
        Query query2=parser2.parse(q);
        booleanQuery.add(query,BooleanClause.Occur.SHOULD);
        booleanQuery.add(query2,BooleanClause.Occur.SHOULD);
        TopDocs hits=is.search(booleanQuery.build(), 100);
        QueryScorer scorer=new QueryScorer(query);
        Fragmenter fragmenter = new SimpleSpanFragmenter(scorer);
        SimpleHTMLFormatter simpleHTMLFormatter=new SimpleHTMLFormatter("<b><font color='red'>","</font></b>");
        Highlighter highlighter=new Highlighter(simpleHTMLFormatter, scorer);
        highlighter.setTextFragmenter(fragmenter);
        List<ProjectSource> articleList=new LinkedList<ProjectSource>();
        for(ScoreDoc scoreDoc:hits.scoreDocs){
            Document doc=is.doc(scoreDoc.doc);
            ProjectSource article=new ProjectSource();
            article.setId(doc.get("id"));
            article.setCreateDate(DateUtils.parseDate(doc.get("publishDate")));
            article.setProjectLable(doc.get("projectLable"));
            article.setIsRecommend(doc.get("isRecommend"));
            article.setIsCheck(doc.get("isCheck"));
            String name=doc.get("name");
            String content= HtmlStrUtil.stripHtml(doc.get("content"));
            if(name!=null){
                TokenStream tokenStream = analyzer.tokenStream("name", new StringReader(name));
                String hName=highlighter.getBestFragment(tokenStream, name);
                if(StringUtils.isEmpty(hName)){
                    article.setTitle(name);
                }else{
                    article.setTitle(hName);
                }
            }
            if(content!=null){
                TokenStream tokenStream = analyzer.tokenStream("content", new StringReader(content));
                String hContent=highlighter.getBestFragment(tokenStream, content);
                if(StringUtils.isEmpty(hContent)){
                    if(content.length()<=200){
                        article.setProjectContent(content);
                    }else{
                        article.setProjectContent(content.substring(0, 200));
                    }
                }else{
                    article.setProjectContent(hContent);
                }
            }
            articleList.add(article);
        }
        return articleList;
    }

}

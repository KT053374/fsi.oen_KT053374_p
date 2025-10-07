///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.config.dao.context.OenContextDao;
//import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
//
///**
// * @author SS6485
// */
//public class MockOenContextDao implements OenContextDao
//{
//   private List<OenContextDo> contextDos = new ArrayList<OenContextDo>();
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NoncontextualNameableDao#findByName(java.lang.String)
//    */
//   @Override
//   public OenContextDo findByName(String name)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NameableDao#findAnyByName(java.lang.String)
//    */
//   @Override
//   public List<OenContextDo> findAnyByName(String name)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NameableDao#findAll()
//    */
//   @Override
//   public List<OenContextDo> findAll()
//   {
//      return new ArrayList<OenContextDo>(contextDos);
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NameableDao#findById(long)
//    */
//   @Override
//   public OenContextDo findById(long id)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NameableDao#add(com.cerner.fsi.oen.config.dao.data.NameableDo)
//    */
//   @Override
//   public void add(OenContextDo o)
//   {
//      this.contextDos.add(o);
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NameableDao#update(com.cerner.fsi.oen.config.dao.data.NameableDo)
//    */
//   @Override
//   public void update(OenContextDo nameable)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.config.dao.NameableDao#delete(com.cerner.fsi.oen.config.dao.data.NameableDo)
//    */
//   @Override
//   public void delete(OenContextDo nameable)
//   {
//      Assert.fail();
//   }
//
//}

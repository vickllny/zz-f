package com.vickllny.zz.app.domain.typehandlers;

import com.vickllny.zz.app.domain.enums.EnumCodeUtil;
import com.vickllny.zz.app.domain.enums.ShopMemberRole;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

@MappedTypes(ShopMemberRole.class)
public class ShopMemberRoleTypeHandler extends BaseTypeHandler<ShopMemberRole> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, ShopMemberRole parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    @Override
    public ShopMemberRole getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String code = rs.getString(columnName);
        return code == null ? null : EnumCodeUtil.fromCode(ShopMemberRole.class, code);
    }

    @Override
    public ShopMemberRole getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String code = rs.getString(columnIndex);
        return code == null ? null : EnumCodeUtil.fromCode(ShopMemberRole.class, code);
    }

    @Override
    public ShopMemberRole getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String code = cs.getString(columnIndex);
        return code == null ? null : EnumCodeUtil.fromCode(ShopMemberRole.class, code);
    }
}
